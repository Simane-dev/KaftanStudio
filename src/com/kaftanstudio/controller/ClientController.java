
package com.kaftanstudio.controller;

import com.kaftanstudio.dao.ClientDAO;
import com.kaftanstudio.model.Client;
import com.kaftanstudio.util.Alerts;

import java.sql.SQLException;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class ClientController {

    @FXML private TableView<Client> table;

    @FXML private TableColumn<Client, String> colNom;
    @FXML private TableColumn<Client, String> colTelephone;
    @FXML private TableColumn<Client, String> colEmail;

    @FXML private TextField tfRecherche;
    @FXML private TextField tfNom;
    @FXML private TextField tfTelephone;
    @FXML private TextField tfEmail;

    private final ClientDAO dao = new ClientDAO();

    @FXML
    public void initialize() {

        table.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        colNom.setMinWidth(80);
        colTelephone.setMinWidth(90);
        colEmail.setMinWidth(100);

        colNom.setPrefWidth(180);
        colTelephone.setPrefWidth(130);
        colEmail.setPrefWidth(200);

        colNom.setCellValueFactory(
            new PropertyValueFactory<>("nom")
        );

        colTelephone.setCellValueFactory(
            new PropertyValueFactory<>("telephone")
        );

        colEmail.setCellValueFactory(
            new PropertyValueFactory<>("email")
        );

        table.getSelectionModel()
             .selectedItemProperty()
             .addListener((_, _, c) -> {

            if (c == null) return;

            tfNom.setText(c.getNom());
            tfTelephone.setText(c.getTelephone());
            tfEmail.setText(c.getEmail());
        });

        tfRecherche.textProperty()
                   .addListener((_, _, _) -> rafraichir());

        rafraichir();
    }

    private void rafraichir() {

        try {

            table.setItems(
                FXCollections.observableArrayList(
                    dao.rechercher(tfRecherche.getText())
                )
            );

        } catch (SQLException e) {

            Alerts.erreur(
                "Erreur base de données : " + e.getMessage()
            );
        }
    }

    private Client lireFormulaire(int id) {

        if (tfNom.getText().trim().isEmpty()
                || tfTelephone.getText().trim().isEmpty()) {

            Alerts.erreur(
                "Le nom et le téléphone sont obligatoires."
            );

            return null;
        }

        return new Client(
            id,
            tfNom.getText().trim(),
            tfTelephone.getText().trim(),
            tfEmail.getText().trim()
        );
    }

    @FXML
    private void handleAjouter() {

        Client c = lireFormulaire(0);

        if (c == null) return;

        try {

            dao.ajouter(c);
            rafraichir();
            handleVider();

        } catch (SQLException e) {

            Alerts.erreur("Erreur : " + e.getMessage());
        }
    }

    @FXML
    private void handleModifier() {

        Client sel = table.getSelectionModel().getSelectedItem();

        if (sel == null) {
            Alerts.erreur("Sélectionnez une cliente.");
            return;
        }

        Client c = lireFormulaire(sel.getId());

        if (c == null) return;

        try {

            dao.modifier(c);
            rafraichir();
            handleVider();

        } catch (SQLException e) {

            Alerts.erreur("Erreur : " + e.getMessage());
        }
    }

    @FXML
    private void handleSupprimer() {

        Client sel = table.getSelectionModel().getSelectedItem();

        if (sel == null) {
            Alerts.erreur("Sélectionnez une cliente.");
            return;
        }

        if (!Alerts.confirmer(
                "Supprimer " + sel.getNom() + " ?")) return;

        try {

            dao.supprimer(sel.getId());
            rafraichir();
            handleVider();

        } catch (SQLException e) {

            Alerts.erreur(
                "Impossible : des réservations existent pour cette cliente."
            );
        }
    }

    @FXML
    private void handleVider() {

        tfNom.clear();
        tfTelephone.clear();
        tfEmail.clear();

        table.getSelectionModel().clearSelection();
    }
}
