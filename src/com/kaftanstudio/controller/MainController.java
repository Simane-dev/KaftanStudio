
package com.kaftanstudio.controller;

import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.control.Button;
import java.net.URL;
import javafx.scene.control.Alert;

import javafx.fxml.FXML;

import javafx.scene.layout.BorderPane;

public class MainController {

    @FXML private BorderPane root;

    @FXML
    public void initialize() {
        showDashboard();
    }

    @FXML
    private void showDashboard() {
        charger("/view/dashboard.fxml");
    }

    @FXML
    private void showCaftans() {
        charger("/view/caftans.fxml");
    }

    @FXML
    private void showClients() {
        charger("/view/clients.fxml");
    }

    @FXML
    private void showReservations() {
        charger("/view/reservations.fxml");
    }

    private void charger(String fxml) {

        try {

            URL url = getClass().getResource(fxml);

            if (url == null) {
                throw new IOException(
                    "Fichier introuvable : " + fxml
                );
            }

            root.setCenter(FXMLLoader.load(url));

        } catch (IOException e) {

            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleLogout() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/view/login.fxml")
            );

            Parent root = loader.load();

            Stage stage = (Stage) logoutButton
                    .getScene()
                    .getWindow();

            stage.setScene(new Scene(root));
            stage.setTitle("KaftanStudio - Connexion");
            stage.centerOnScreen();

        } catch (IOException e) {
            e.printStackTrace();

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur");
            alert.setHeaderText("Erreur de déconnexion");
            alert.setContentText(
                "Impossible de retourner à la connexion."
            );
            alert.showAndWait();
        }
        
    }
    @FXML
    private Button logoutButton;
}

