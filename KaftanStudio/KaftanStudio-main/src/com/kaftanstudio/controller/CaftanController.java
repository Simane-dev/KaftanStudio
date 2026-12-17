
package com.kaftanstudio.controller;

import com.kaftanstudio.dao.CaftanDAO;
import com.kaftanstudio.model.Caftan;
import com.kaftanstudio.util.Alerts;

import java.io.File;

import java.sql.SQLException;
import java.util.concurrent.TimeUnit;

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

        table.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        table.setRowFactory(_ -> {
            TableRow<Caftan> row = new TableRow<>();
            row.setPrefHeight(75);
            return row;
        });

        colPhoto.setMinWidth(55);
        colNom.setMinWidth(65);
        colCouleur.setMinWidth(60);
        colTaille.setMinWidth(45);
        colPrix.setMinWidth(65);

        colPhoto.setPrefWidth(75);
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

        colPhoto.setCellFactory(_ -> new TableCell<Caftan, String>() {

            private final ImageView imageView = new ImageView();

            {
                imageView.setFitWidth(55);
                imageView.setFitHeight(65);
                imageView.setPreserveRatio(true);
                imageView.setSmooth(true);
            }

            @Override
            protected void updateItem(String nomImage, boolean empty) {
                super.updateItem(nomImage, empty);

                if (empty || nomImage == null || nomImage.isBlank()) {
                    imageView.setImage(null);
                    setGraphic(null);
                    return;
                }

                Image image = charger(nomImage);

                if (image == null) {
                    imageView.setImage(null);
                    setGraphic(null);
                } else {
                    imageView.setImage(image);
                    setGraphic(imageView);
                }
            }
        });

        table.getSelectionModel()
            .selectedItemProperty()
            .addListener((_, _, caftan) -> {

                if (caftan == null) return;

                tfNom.setText(caftan.getNom());
                tfCouleur.setText(caftan.getCouleur());
                cbTaille.setValue(caftan.getTaille());
                tfPrix.setText(String.valueOf(caftan.getPrixJour()));

                imageChoisie = caftan.getImage();

                imgApercu.setImage(charger(imageChoisie));
                imgApercu.setVisible(true);
                imgApercu.setManaged(true);
            });

        tfRecherche.textProperty().addListener(
            (_, _, _) -> rafraichir()
        );

        rafraichir();
    }

    private Image charger(String nomImage) {

        if (nomImage == null || nomImage.isBlank()) {
            return null;
        }

        File fichier = new File("images", nomImage);

        if (!fichier.exists()) {
            System.out.println(
                "Image introuvable : " + fichier.getAbsolutePath()
            );
            return null;
        }

        Image image = new Image(
            fichier.toURI().toString(),
            false
        );

        if (image.isError()) {
            System.out.println(
                "Erreur image [" + nomImage + "] : "
                + image.getException()
            );
            return null;
        }

        System.out.println(
            "Image chargée : " + nomImage
            + " | " + image.getWidth()
            + " x " + image.getHeight()
        );

        return image;
    }

    // Conversion automatique vers PNG avec ImageMagick

private File convertirVersPng(File source) throws Exception {

    File dossierImages = new File("images");

    if (!dossierImages.exists()) {
        dossierImages.mkdirs();
    }

    String nom = source.getName();
    int extension = nom.lastIndexOf('.');

    String nomSansExtension = extension > 0
        ? nom.substring(0, extension)
        : nom;

    File destination = new File(
        dossierImages,
        nomSansExtension + "_converted.png"
    );

    ProcessBuilder builder = new ProcessBuilder(
        "C:\\Program Files\\ImageMagick-7.1.2-Q16-HDRI\\magick.exe",
        source.getAbsolutePath(),
        "-auto-orient",
        destination.getAbsolutePath()
    );

    builder.redirectErrorStream(true);
    builder.redirectOutput(ProcessBuilder.Redirect.DISCARD);

    Process process = builder.start();

    boolean termine = process.waitFor(60, TimeUnit.SECONDS);

    if (!termine) {
        process.destroyForcibly();
        throw new Exception("La conversion a dépassé 60 secondes.");
    }

    if (process.exitValue() != 0
            || !destination.exists()
            || destination.length() == 0) {

        throw new Exception(
            "ImageMagick n'a pas pu convertir cette image."
        );
    }

    return destination;
}


    @FXML
    private void handleChoisirPhoto() {

        File dossierImages = new File("images");

        if (!dossierImages.exists()) {
            dossierImages.mkdirs();
        }

        FileChooser chooser = new FileChooser();

        chooser.setTitle("Choisir une photo du caftan");

        chooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter(
                "Toutes les images",
                "*.*"
            )
        );

        chooser.setInitialDirectory(dossierImages);

        File fichier = chooser.showOpenDialog(
            imgApercu.getScene().getWindow()
        );

        if (fichier == null) {
            return;
        }

        try {

            File imageConvertie = convertirVersPng(fichier);

            Image image = new Image(
                imageConvertie.toURI().toString(),
                false
            );

            if (image.isError() || image.getWidth() <= 0) {
                throw new Exception("Impossible de charger l'image convertie.");
            }

            imageChoisie = imageConvertie.getName();

            imgApercu.setImage(null);
            imgApercu.setImage(image);

            imgApercu.setFitWidth(180);
            imgApercu.setFitHeight(180);
            imgApercu.setPreserveRatio(true);

            imgApercu.setVisible(true);
            imgApercu.setManaged(true);
            imgApercu.setOpacity(1);
            imgApercu.toFront();

            System.out.println(
                "Photo sélectionnée : "
                + imageConvertie.getAbsolutePath()
            );

            System.out.println(
                "Dimensions : "
                + image.getWidth() + " x " + image.getHeight()
            );

        } catch (Exception e) {

            Alerts.erreur(
                "Erreur lors du chargement de la photo : "
                + e.getMessage()
            );

            e.printStackTrace();
        }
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

        Caftan caftan = lireFormulaire(0);

        if (caftan == null) return;

        try {
            dao.ajouter(caftan);
            rafraichir();
            handleVider();

        } catch (SQLException e) {
            Alerts.erreur("Erreur : " + e.getMessage());
        }
    }

    @FXML
    private void handleModifier() {

        Caftan selection = table.getSelectionModel().getSelectedItem();

        if (selection == null) {
            Alerts.erreur("Sélectionnez un caftan.");
            return;
        }

        Caftan caftan = lireFormulaire(selection.getId());

        if (caftan == null) return;

        try {
            dao.modifier(caftan);
            rafraichir();
            handleVider();

        } catch (SQLException e) {
            Alerts.erreur("Erreur : " + e.getMessage());
        }
    }

    @FXML
    private void handleSupprimer() {

        Caftan selection = table.getSelectionModel().getSelectedItem();

        if (selection == null) {
            Alerts.erreur("Sélectionnez un caftan.");
            return;
        }

        if (!Alerts.confirmer(
                "Supprimer " + selection.getNom() + " ?")) {
            return;
        }

        try {
            dao.supprimer(selection.getId());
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
        imageChoisie = null;

        imgApercu.setImage(null);
        imgApercu.setVisible(true);
        imgApercu.setManaged(true);

        table.getSelectionModel().clearSelection();
    }
}
