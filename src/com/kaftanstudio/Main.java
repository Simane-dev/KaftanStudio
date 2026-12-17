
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

        URL fxmlURL = getClass().getResource("/view/login.fxml");

        if (fxmlURL == null) {
            throw new IllegalStateException(
                "Fichier login.fxml introuvable dans src/view/"
            );
        }

        Parent root = FXMLLoader.load(fxmlURL);

        Scene scene = new Scene(root, 520, 620);

       URL cssURL = getClass().getResource("/css/style.css");

if (cssURL != null) {
    scene.getStylesheets().add(cssURL.toExternalForm());
    System.out.println("CSS chargé : " + cssURL);
} else {
    System.out.println("ERREUR : style.css introuvable !");
}

        stage.setTitle("Kaftan Studio | Administration");
        stage.setMinWidth(480);
        stage.setMinHeight(560);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
