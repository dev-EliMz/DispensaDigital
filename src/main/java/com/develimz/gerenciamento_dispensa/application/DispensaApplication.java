package com.develimz.gerenciamento_dispensa.application;

import javafx.application.Application;
import javafx.concurrent.Worker;
import javafx.scene.Scene;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import netscape.javascript.JSObject;

public class DispensaApplication extends Application {

    @Override
    public void start(Stage primaryStage) {

        WebView webView = new WebView();

        webView.getEngine().getLoadWorker().stateProperty().addListener(
                (observable, oldState, newState) -> {
                    if (newState == Worker.State.SUCCEEDED) {

                        JSObject window = (JSObject) webView.getEngine()
                                .executeScript("window");

                        window.setMember("javaBridge", new JavaBridge());

                        System.out.println("JavaBridge registrada!");
                    }
                }
        );

        webView.getEngine().load(
                getClass().getResource("/web/index.html").toExternalForm()
        );

        Scene scene = new Scene(webView, 1000, 700);

        primaryStage.setTitle("Dispensa Digital");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}