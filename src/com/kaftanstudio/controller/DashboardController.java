
package com.kaftanstudio.controller;

import com.kaftanstudio.dao.StatDAO;
import com.kaftanstudio.util.Alerts;

import java.sql.SQLException;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class DashboardController {

    @FXML private Label lblCaftans;
    @FXML private Label lblClients;
    @FXML private Label lblReservations;
    @FXML private Label lblDisponibles;

    private final StatDAO statDAO = new StatDAO();

    @FXML
    public void initialize() {

        try {

            lblCaftans.setText(
                String.valueOf(statDAO.compter("caftan"))
            );

            lblClients.setText(
                String.valueOf(statDAO.compter("client"))
            );

            lblReservations.setText(
                String.valueOf(statDAO.compter("reservation"))
            );

            lblDisponibles.setText(
                String.valueOf(statDAO.compterDisponibles())
            );

        } catch (SQLException e) {

            Alerts.erreur(
                "Erreur base de données : " + e.getMessage()
            );
        }
    }
}
