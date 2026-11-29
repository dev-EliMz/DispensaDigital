package com.develimz.gerenciamento_dispensa.application;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.web.WebView;
import javafx.stage.Stage;

public class DispensaApplication  extends Application {
    @Override
    public void start(Stage primaryStage) throws Exception {

        //vai exibir o conteudo web
        WebView webView = new WebView();

        webView.getEngine().load(getClass().getResource("/web/index.html").toExternalForm());

        //cena que vai receber o webview
        Scene scene = new Scene(webView);


        //config da janela
        primaryStage.setTitle("Dispensa Digital");
        primaryStage.setScene(scene);
        primaryStage.show();



    }

    public static void main(String[] args) {
        launch(args);
    }
}
