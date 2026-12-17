
package com.kaftanstudio.controller;

import java.io.IOException;
import java.net.URL;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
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
}
