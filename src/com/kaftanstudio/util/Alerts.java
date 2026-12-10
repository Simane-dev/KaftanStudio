package com.kaftanstudio.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

/** Petites boîtes de dialogue réutilisées par les contrôleurs. */
public class Alerts {
    public static void info(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg).showAndWait();
    }
    public static void erreur(String msg) {
        new Alert(Alert.AlertType.WARNING, msg).showAndWait();
    }
    public static boolean confirmer(String msg) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, msg, ButtonType.YES, ButtonType.NO);
        return a.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }
}
