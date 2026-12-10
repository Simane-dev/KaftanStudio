package com.kaftanstudio.dao;

import com.kaftanstudio.util.DBConnection;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Requêtes de comptage pour le Dashboard. */
public class StatDAO {

    // "caftan", "client" ou "reservation" : le nom vient du code, jamais de l'utilisateur
    public int compter(String table) throws SQLException {
        try (Connection cn = DBConnection.getConnection();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + table)) {
            rs.next();
            return rs.getInt(1);
        }
    }

    /** Caftans sans réservation confirmée aujourd'hui. */
    public int compterDisponibles() throws SQLException {
        String sql = "SELECT COUNT(*) FROM caftan WHERE id NOT IN "
                   + "(SELECT caftan_id FROM reservation "
                   + " WHERE statut='CONFIRMEE' AND CURDATE() BETWEEN date_debut AND date_fin)";
        try (Connection cn = DBConnection.getConnection();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
