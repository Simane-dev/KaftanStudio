package com.kaftanstudio.controller;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.layout.BorderPane;

/** Gère la sidebar : chaque bouton charge un FXML dans la zone centrale. */
public class MainController {
    @FXML private BorderPane root;

    @FXML
    public void initialize() { showDashboard(); }

    @FXML private void showDashboard()    { charger("/view/dashboard.fxml"); }
    @FXML private void showCaftans()      { charger("/view/caftans.fxml"); }
    @FXML private void showClients()      { charger("/view/clients.fxml"); }
    @FXML private void showReservations() { charger("/view/reservations.fxml"); }

    private void charger(String fxml) {
        try {
            root.setCenter(javafx.fxml.FXMLLoader.load(getClass().getResource(fxml)));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
