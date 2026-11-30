package com.develimz.gerenciamento_dispensa.application;

import java.sql.Connection;

import com.develimz.gerenciamento_dispensa.database.ConnectionFactory;
import com.develimz.gerenciamento_dispensa.database.DataBaseConnection;
import com.develimz.gerenciamento_dispensa.database.DataBaseInitialize;
import com.develimz.gerenciamento_dispensa.entities.Dispensa;
import com.develimz.gerenciamento_dispensa.repository.CategoriaRepository;
import com.develimz.gerenciamento_dispensa.repository.ItemRepository;

import javafx.application.Application;
import javafx.concurrent.Worker;
import javafx.scene.Scene;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import netscape.javascript.JSObject;

public class DispensaApplication extends Application {

	private DispensaBootstrap bootstrap;
    private Dispensa dispensa;

    @Override
    public void start(Stage primaryStage) {

    	// 1. Cria a fábrica de conexões.
        ConnectionFactory connectionFactory = DataBaseConnection::getConnection;

        // 2. Garante que as tabelas existam.
        try (Connection connection = connectionFactory.getConnection()) {
            DataBaseInitialize.initialize(connection);
        } catch (Exception e) {
			System.out.println("Falha ao inicializar o banco de dados.");
		}

        // 3. Cria os repositories.
        CategoriaRepository categoriaRepository =
                new CategoriaRepository(connectionFactory);

        ItemRepository itemRepository =
                new ItemRepository(connectionFactory);

        // 4. Cria o bootstrap.
        bootstrap = new DispensaBootstrap(
                connectionFactory,
                itemRepository,
                categoriaRepository
        );

        // 5. Carrega os dados do banco para a memória.
        dispensa = bootstrap.carregarDispensa();

        // Monta a comunicação com o WebView.
        JavaBridge javaBridge =
            ApplicationConfig.criarJavaBridge(dispensa);

        WebView webView = new WebView();

        WebEngine engine = webView.getEngine();

        engine.setOnAlert(event -> {
            System.out.println("ALERT JavaScript: " + event.getData());
        });



        engine.getLoadWorker().stateProperty().addListener(
            (observable, oldState, newState) -> {

                if (newState == Worker.State.SUCCEEDED) {
                    JSObject window = (JSObject) engine.executeScript("window");

                    // Disponibiliza a comunicação entre Java e JavaScript
                    window.setMember("javaBridge", javaBridge);

                    // Carrega os dados somente depois de disponibilizar a ponte
                    engine.executeScript("window.carregarDados();");
                }
            }
        );

        engine.load(
                getClass().getResource("/web/index.html").toExternalForm()
        );

        Scene scene = new Scene(webView, 1000, 700);

        primaryStage.setTitle("Dispensa Digital");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    @Override
    public void stop() {

        if (bootstrap != null && dispensa != null) {

            try {
                bootstrap.salvarDispensa(dispensa);

                System.out.println(
                    "Dados da dispensa salvos com sucesso."
                );

            } catch (Exception e) {

                System.err.println(
                    "Erro ao salvar os dados da dispensa: "
                    + e.getMessage()
                );

                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}