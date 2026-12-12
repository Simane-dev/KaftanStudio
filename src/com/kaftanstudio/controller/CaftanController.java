
package com.kaftanstudio.controller;

import com.kaftanstudio.dao.CaftanDAO;
import com.kaftanstudio.model.Caftan;
import com.kaftanstudio.util.Alerts;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;

public class CaftanController {

    @FXML private TableView<Caftan> table;

    @FXML private TableColumn<Caftan, String> colPhoto;
    @FXML private TableColumn<Caftan, String> colNom;
    @FXML private TableColumn<Caftan, String> colCouleur;
    @FXML private TableColumn<Caftan, String> colTaille;
    @FXML private TableColumn<Caftan, Double> colPrix;

    @FXML private TextField tfRecherche;
    @FXML private TextField tfNom;
    @FXML private TextField tfCouleur;
    @FXML private TextField tfPrix;

    @FXML private ComboBox<String> cbTaille;
    @FXML private ImageView imgApercu;

    private final CaftanDAO dao = new CaftanDAO();
    private String imageChoisie;

    @FXML
    public void initialize() {

        // Adapter les colonnes à la largeur du tableau
        table.setColumnResizePolicy(
        		TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        colPhoto.setMinWidth(45);
        colNom.setMinWidth(65);
        colCouleur.setMinWidth(60);
        colTaille.setMinWidth(45);
        colPrix.setMinWidth(65);

        colPhoto.setPrefWidth(65);
        colNom.setPrefWidth(120);
        colCouleur.setPrefWidth(85);
        colTaille.setPrefWidth(60);
        colPrix.setPrefWidth(100);

        cbTaille.setItems(
            FXCollections.observableArrayList("S", "M", "L", "XL")
        );

        colNom.setCellValueFactory(
            new PropertyValueFactory<>("nom")
        );

        colCouleur.setCellValueFactory(
            new PropertyValueFactory<>("couleur")
        );

        colTaille.setCellValueFactory(
            new PropertyValueFactory<>("taille")
        );

        colPrix.setCellValueFactory(
            new PropertyValueFactory<>("prixJour")
        );

        colPhoto.setCellValueFactory(
            new PropertyValueFactory<>("image")
        );

        // Affichage des photos
        colPhoto.setCellFactory(_ -> new TableCell<Caftan, String>() {

            private final ImageView iv = new ImageView();

            {
                iv.setFitWidth(50);
                iv.setFitHeight(60);
                iv.setPreserveRatio(true);
                iv.setSmooth(true);
            }

            @Override
            protected void updateItem(String nomImage, boolean empty) {

                super.updateItem(nomImage, empty);

                if (empty || nomImage == null || nomImage.isEmpty()) {
                    iv.setImage(null);
                    setGraphic(null);
                    return;
                }

                Image img = charger(nomImage);

                if (img == null) {
                    iv.setImage(null);
                    setGraphic(null);
                } else {
                    iv.setImage(img);
                    setGraphic(iv);
                }
            }
        });

        // Sélection d'un caftan
        table.getSelectionModel()
             .selectedItemProperty()
             .addListener((_, _, c) -> {

            if (c == null) {
                return;
            }

            tfNom.setText(c.getNom());
            tfCouleur.setText(c.getCouleur());
            cbTaille.setValue(c.getTaille());
            tfPrix.setText(String.valueOf(c.getPrixJour()));

            imageChoisie = c.getImage();
            imgApercu.setImage(charger(imageChoisie));
        });

        // Recherche automatique
        tfRecherche.textProperty()
                   .addListener((_, _, _) -> rafraichir());

        rafraichir();
    }

    private Image charger(String nomImage) {

        if (nomImage == null || nomImage.isEmpty()) {
            return null;
        }

        File f = new File("images/" + nomImage);

        if (!f.exists()) {
            return null;
        }

        return new Image(f.toURI().toString());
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

    @FXML
    private void handleChoisirPhoto() {

        FileChooser fc = new FileChooser();

        fc.getExtensionFilters().add(
            new FileChooser.ExtensionFilter(
                "Images", "*.png", "*.jpg", "*.jpeg"
            )
        );

        File f = fc.showOpenDialog(table.getScene().getWindow());

        if (f == null) {
            return;
        }

        try {

            File dossier = new File("images");
            dossier.mkdirs();

            File dest = new File(dossier, f.getName());

            Files.copy(
                f.toPath(),
                dest.toPath(),
                StandardCopyOption.REPLACE_EXISTING
            );

            imageChoisie = f.getName();
            imgApercu.setImage(charger(imageChoisie));

        } catch (Exception e) {

            Alerts.erreur("Impossible de copier la photo.");
        }
    }

    private Caftan lireFormulaire(int id) {

        if (tfNom.getText().trim().isEmpty()
                || tfCouleur.getText().trim().isEmpty()
                || cbTaille.getValue() == null
                || tfPrix.getText().trim().isEmpty()) {

            Alerts.erreur("Veuillez remplir tous les champs.");
            return null;
        }

        double prix;

        try {

            prix = Double.parseDouble(tfPrix.getText().trim());

        } catch (NumberFormatException e) {

            Alerts.erreur("Le prix doit être un nombre.");
            return null;
        }

        if (prix <= 0) {

            Alerts.erreur("Le prix doit être positif.");
            return null;
        }

        return new Caftan(
            id,
            tfNom.getText().trim(),
            tfCouleur.getText().trim(),
            cbTaille.getValue(),
            prix,
            imageChoisie
        );
    }

    @FXML
    private void handleAjouter() {

        Caftan c = lireFormulaire(0);

        if (c == null) {
            return;
        }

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

        Caftan sel = table.getSelectionModel().getSelectedItem();

        if (sel == null) {

            Alerts.erreur("Sélectionnez un caftan.");
            return;
        }

        Caftan c = lireFormulaire(sel.getId());

        if (c == null) {
            return;
        }

        try {

            dao.modifier(c);
            rafraichir();

        } catch (SQLException e) {

            Alerts.erreur("Erreur : " + e.getMessage());
        }
    }

    @FXML
    private void handleSupprimer() {

        Caftan sel = table.getSelectionModel().getSelectedItem();

        if (sel == null) {

            Alerts.erreur("Sélectionnez un caftan.");
            return;
        }

        if (!Alerts.confirmer("Supprimer " + sel.getNom() + " ?")) {
            return;
        }

        try {

            dao.supprimer(sel.getId());
            rafraichir();
            handleVider();

        } catch (SQLException e) {

            Alerts.erreur(
                "Impossible : des réservations existent pour ce caftan."
            );
        }
    }

    @FXML
    private void handleVider() {

        tfNom.clear();
        tfCouleur.clear();
        tfPrix.clear();

        cbTaille.setValue(null);

        imgApercu.setImage(null);
        imageChoisie = null;

        table.getSelectionModel().clearSelection();
    }
}
