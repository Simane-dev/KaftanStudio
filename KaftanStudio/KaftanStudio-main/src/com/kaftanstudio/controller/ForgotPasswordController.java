package com.kaftanstudio.controller;

import com.kaftanstudio.dao.AuthDAO;
import com.kaftanstudio.util.Alerts;
import com.kaftanstudio.util.CodeUtil;
import com.kaftanstudio.util.EmailService;
import com.kaftanstudio.util.PasswordUtil;
import java.time.LocalDateTime;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import com.kaftanstudio.Main;

public class ForgotPasswordController {
    @FXML private TextField tfEmail;
    @FXML private TextField tfCode;
    @FXML private PasswordField pfNewPassword;
    @FXML private PasswordField pfConfirmPassword;
    @FXML private Button btnVerify;
    @FXML private Button btnReset;
    @FXML private Label lblStatus;

    private final AuthDAO dao = new AuthDAO();
    private String email;

    @FXML
    private void envoyerCode() {
        email = tfEmail.getText().trim().toLowerCase();
        if (email.isBlank() || !email.contains("@")) {
            Alerts.erreur("Saisissez une adresse e-mail valide.");
            return;
        }
        try {
            if (!dao.emailExists(email)) {
                Alerts.info("Si cette adresse correspond à un compte, un code sera envoyé.");
                return;
            }
            String code = CodeUtil.generate();
            dao.saveResetCode(email, CodeUtil.hash(code), LocalDateTime.now().plusMinutes(10));
            EmailService.envoyerCode(email, code);
            lblStatus.setText("Code envoyé. Vérifiez votre boîte e-mail.");
            tfCode.setDisable(false);
            btnVerify.setDisable(false);
        } catch (Exception e) {
            Alerts.erreur("Envoi impossible : " + e.getMessage());
        }
    }

    @FXML
    private void verifierCode() {
        if (email == null || tfCode.getText().trim().length() != 6) {
            Alerts.erreur("Saisissez le code à 6 chiffres reçu par e-mail.");
            return;
        }
        try {
            if (!dao.validateResetCode(email, CodeUtil.hash(tfCode.getText().trim()))) {
                Alerts.erreur("Code invalide ou expiré. Vérifiez le code ou demandez-en un nouveau.");
                return;
            }
            pfNewPassword.setDisable(false);
            pfConfirmPassword.setDisable(false);
            btnReset.setDisable(false);
            lblStatus.setText("Code vérifié. Choisissez un nouveau mot de passe.");
            btnVerify.setDisable(true);
        } catch (Exception e) {
            Alerts.erreur("Vérification impossible : " + e.getMessage());
        }
    }

    @FXML
    private void changerMotDePasse() {
        String password = pfNewPassword.getText();
        if (password.length() < 8) {
            Alerts.erreur("Le nouveau mot de passe doit contenir au moins 8 caractères.");
            return;
        }
        if (!password.equals(pfConfirmPassword.getText())) {
            Alerts.erreur("Les deux mots de passe ne correspondent pas.");
            return;
        }
        try {
            dao.updatePassword(email, PasswordUtil.hash(password));
            Alerts.info("Mot de passe modifié. Vous pouvez maintenant vous connecter.");
            retourConnexion();
        } catch (Exception e) {
            Alerts.erreur("Modification impossible : " + e.getMessage());
        }
    }

    @FXML
    private void retourConnexion() {
        try {
            Parent page = FXMLLoader.load(Main.class.getResource("/view/login.fxml"));
            Stage stage = (Stage) tfEmail.getScene().getWindow();
            Scene scene = new Scene(page, 520, 650);
            if (Main.class.getResource("/css/style.css") != null) {
                scene.getStylesheets().add(Main.class.getResource("/css/style.css").toExternalForm());
            }
            stage.setScene(scene);
            stage.centerOnScreen();
        } catch (Exception e) {
            Alerts.erreur("Impossible de revenir à la connexion.");
        }
    }
}
