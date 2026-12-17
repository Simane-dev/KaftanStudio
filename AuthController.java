package com.kaftanstudio.controller;

import com.kaftanstudio.Main;
import com.kaftanstudio.dao.AuthDAO;
import com.kaftanstudio.util.Alerts;
import com.kaftanstudio.util.PasswordUtil;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class AuthController {
    @FXML private Label lblTitre;
    @FXML private Label lblInfo;
    @FXML private TextField tfEmail;
    @FXML private PasswordField pfPassword;
    @FXML private PasswordField pfConfirm;
    @FXML private Button btnAction;
    @FXML private Hyperlink linkForgot;
    @FXML private Hyperlink linkCreateSecond;

    private final AuthDAO dao = new AuthDAO();
    private boolean setupMode;

    @FXML
    public void initialize() {
        try {
            int totalAdmins = dao.countAdmins();

            if (totalAdmins == 0) {
                activerModeCreation("Créer le premier compte administrateur",
                        "Première utilisation : configurez le compte administrateur.");
            } else if (totalAdmins == 1) {
                linkCreateSecond.setVisible(true);
                linkCreateSecond.setManaged(true);
            }
        } catch (Exception e) {
            lblInfo.setText("Connexion à la base de données impossible.");
            btnAction.setDisable(true);
        }
    }

    private void activerModeCreation(String titre, String information) {
        setupMode = true;
        lblTitre.setText(titre);
        lblInfo.setText(information);
        pfConfirm.setVisible(true);
        pfConfirm.setManaged(true);
        btnAction.setText("Créer le compte");
        linkForgot.setVisible(false);
        linkForgot.setManaged(false);
        linkCreateSecond.setVisible(false);
        linkCreateSecond.setManaged(false);
    }

    @FXML
    private void ouvrirCreationDeuxieme() {
        try {
            if (dao.countAdmins() >= 2) {
                linkCreateSecond.setVisible(false);
                linkCreateSecond.setManaged(false);
                Alerts.info("Les deux comptes administrateurs sont déjà créés.");
                return;
            }
            activerModeCreation("Créer le deuxième administrateur",
                    "Un deuxième compte administrateur peut être ajouté.");
        } catch (Exception e) {
            Alerts.erreur("Impossible de vérifier les comptes administrateurs.");
        }
    }

    @FXML
    private void handleAction() {
        String email = tfEmail.getText().trim().toLowerCase();
        String password = pfPassword.getText();

        if (email.isBlank() || !email.contains("@") || password.isBlank()) {
            Alerts.erreur("Saisissez une adresse e-mail et un mot de passe valides.");
            return;
        }

        try {
            if (setupMode) {
                if (password.length() < 8) {
                    Alerts.erreur("Le mot de passe doit contenir au moins 8 caractères.");
                    return;
                }
                if (!password.equals(pfConfirm.getText())) {
                    Alerts.erreur("Les deux mots de passe ne correspondent pas.");
                    return;
                }

                dao.createAdmin(email, PasswordUtil.hash(password));
                Alerts.info("Compte administrateur créé avec succès.");
                ouvrirApplication();
            } else {
                String hash = dao.getPasswordHash(email);
                if (hash == null || !PasswordUtil.verify(password, hash)) {
                    Alerts.erreur("Adresse e-mail ou mot de passe incorrect.");
                    return;
                }
                ouvrirApplication();
            }
        } catch (Exception e) {
            String message = e.getMessage();
            if (message != null && message.contains("Deux comptes administrateurs maximum")) {
                Alerts.erreur("Les deux comptes administrateurs sont déjà créés.");
                return;
            }
            Alerts.erreur("Opération impossible : " + message);
        }
    }

    @FXML
    private void ouvrirRecuperation() {
        try {
            Parent page = FXMLLoader.load(Main.class.getResource("/view/forgot-password.fxml"));
            Stage stage = (Stage) btnAction.getScene().getWindow();
            Scene scene = new Scene(page, 520, 650);
            if (Main.class.getResource("/css/style.css") != null) {
                scene.getStylesheets().add(Main.class.getResource("/css/style.css").toExternalForm());
            }
            stage.setScene(scene);
            stage.centerOnScreen();
        } catch (IOException e) {
            Alerts.erreur("Impossible d'ouvrir la récupération du mot de passe.");
        }
    }

    private void ouvrirApplication() throws IOException {
        Parent page = FXMLLoader.load(Main.class.getResource("/view/main.fxml"));
        Stage stage = (Stage) btnAction.getScene().getWindow();
        Scene scene = new Scene(page, 1100, 700);
        if (Main.class.getResource("/css/style.css") != null) {
            scene.getStylesheets().add(Main.class.getResource("/css/style.css").toExternalForm());
        }
        stage.setTitle("Kaftan Studio");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.centerOnScreen();
    }
}
