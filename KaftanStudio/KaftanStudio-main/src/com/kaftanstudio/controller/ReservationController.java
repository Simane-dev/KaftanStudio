
package com.kaftanstudio.controller;

import com.kaftanstudio.dao.CaftanDAO;
import com.kaftanstudio.dao.ClientDAO;
import com.kaftanstudio.dao.ReservationDAO;
import com.kaftanstudio.model.Caftan;
import com.kaftanstudio.model.Client;
import com.kaftanstudio.model.Reservation;
import com.kaftanstudio.util.Alerts;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class ReservationController {

    @FXML private ComboBox<Client> cbClient;
    @FXML private ComboBox<Caftan> cbCaftan;

    @FXML private DatePicker dpDebut;
    @FXML private DatePicker dpFin;

    @FXML private Label lblPrixTotal;

    @FXML private TableView<Reservation> table;

    @FXML private TableColumn<Reservation, String> colClient;
    @FXML private TableColumn<Reservation, String> colCaftan;
    @FXML private TableColumn<Reservation, LocalDate> colDebut;
    @FXML private TableColumn<Reservation, LocalDate> colFin;
    @FXML private TableColumn<Reservation, Double> colPrix;
    @FXML private TableColumn<Reservation, String> colStatut;

    private final ReservationDAO resDAO = new ReservationDAO();
    private final ClientDAO clientDAO = new ClientDAO();
    private final CaftanDAO caftanDAO = new CaftanDAO();

    @FXML
    public void initialize() {

        colClient.setCellValueFactory(
            new PropertyValueFactory<>("clientNom")
        );

        colCaftan.setCellValueFactory(
            new PropertyValueFactory<>("caftanNom")
        );

        colDebut.setCellValueFactory(
            new PropertyValueFactory<>("dateDebut")
        );

        colFin.setCellValueFactory(
            new PropertyValueFactory<>("dateFin")
        );

        colPrix.setCellValueFactory(
            new PropertyValueFactory<>("prixTotal")
        );

        colStatut.setCellValueFactory(
            new PropertyValueFactory<>("statut")
        );

        // Ajustement automatique des colonnes
        table.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);

        colClient.setMinWidth(90);
        colCaftan.setMinWidth(90);
        colDebut.setMinWidth(75);
        colFin.setMinWidth(75);
        colPrix.setMinWidth(80);
        colStatut.setMinWidth(75);

        colClient.setPrefWidth(150);
        colCaftan.setPrefWidth(150);
        colDebut.setPrefWidth(110);
        colFin.setPrefWidth(110);
        colPrix.setPrefWidth(110);
        colStatut.setPrefWidth(110);

        try {
            cbClient.setItems(
                FXCollections.observableArrayList(
                    clientDAO.rechercher("")
                )
            );

            cbCaftan.setItems(
                FXCollections.observableArrayList(
                    caftanDAO.rechercher("")
                )
            );

        } catch (SQLException e) {
            Alerts.erreur("Erreur base de données : " + e.getMessage());
        }

        rafraichir();

        cbCaftan.valueProperty().addListener((_, _, _) -> calculerPrix());

        dpDebut.valueProperty().addListener((_, _, _) -> calculerPrix());

        dpFin.valueProperty().addListener((_, _, _) -> calculerPrix());
    }

    private void rafraichir() {

        try {
            table.setItems(
                FXCollections.observableArrayList(
                    resDAO.historique()
                )
            );

        } catch (SQLException e) {
            Alerts.erreur("Erreur base de données : " + e.getMessage());
        }
    }

    private double calculerPrix() {

        Caftan caftan = cbCaftan.getValue();

        if (caftan == null
                || dpDebut.getValue() == null
                || dpFin.getValue() == null) {

            lblPrixTotal.setText("0 DH");
            return 0;
        }

        long jours = ChronoUnit.DAYS.between(
            dpDebut.getValue(),
            dpFin.getValue()
        ) + 1;

        if (jours <= 0) {
            lblPrixTotal.setText("0 DH");
            return 0;
        }

        double total = jours * caftan.getPrixJour();

        lblPrixTotal.setText(
            total + " DH (" + jours + " jour(s))"
        );

        return total;
    }

    @FXML
    private void handleReserver() {

        if (cbClient.getValue() == null
                || cbCaftan.getValue() == null
                || dpDebut.getValue() == null
                || dpFin.getValue() == null) {

            Alerts.erreur("Veuillez remplir tous les champs.");
            return;
        }

        if (dpFin.getValue().isBefore(dpDebut.getValue())) {
            Alerts.erreur(
                "La date de fin doit être après la date de début."
            );
            return;
        }

        try {

            if (!resDAO.estDisponible(
                    cbCaftan.getValue().getId(),
                    dpDebut.getValue(),
                    dpFin.getValue())) {

                Alerts.erreur(
                    "Ce caftan est déjà réservé sur cette période."
                );
                return;
            }

            Reservation reservation = new Reservation(
                0,
                cbClient.getValue().getId(),
                cbCaftan.getValue().getId(),
                dpDebut.getValue(),
                dpFin.getValue(),
                calculerPrix(),
                "CONFIRMEE"
            );

            resDAO.ajouter(reservation);

            rafraichir();

            Alerts.info("Réservation enregistrée.");

        } catch (SQLException e) {
            Alerts.erreur("Erreur : " + e.getMessage());
        }
    }

    @FXML
    private void handleAnnuler() {

        Reservation selection =
            table.getSelectionModel().getSelectedItem();

        if (selection == null) {
            Alerts.erreur("Sélectionnez une réservation.");
            return;
        }

        if ("ANNULEE".equals(selection.getStatut())) {
            Alerts.erreur("Déjà annulée.");
            return;
        }

        if (!Alerts.confirmer("Annuler cette réservation ?")) {
            return;
        }

        try {

            resDAO.annuler(selection.getId());

            rafraichir();

        } catch (SQLException e) {
            Alerts.erreur("Erreur : " + e.getMessage());
        }
    }
}
