
package com.kaftanstudio;

import java.net.URL;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        URL fxmlURL = getClass().getResource("/view/main.fxml");

        if (fxmlURL == null) {
            throw new IllegalStateException(
                "Fichier main.fxml introuvable dans src/view/"
            );
        }

        Parent root = FXMLLoader.load(fxmlURL);

        Scene scene = new Scene(root, 1100, 700);

        URL cssURL = getClass().getResource("/css/style.css");

        if (cssURL != null) {
            scene.getStylesheets().add(cssURL.toExternalForm());
        }

        stage.setTitle("Kaftan Studio");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
