package com.kaftanstudio.dao;

import com.kaftanstudio.model.Caftan;
import com.kaftanstudio.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CaftanDAO {

    public void ajouter(Caftan c) throws SQLException {
        String sql = "INSERT INTO caftan(nom, couleur, taille, prix_jour, image) VALUES(?,?,?,?,?)";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getNom());
            ps.setString(2, c.getCouleur());
            ps.setString(3, c.getTaille());
            ps.setDouble(4, c.getPrixJour());
            ps.setString(5, c.getImage());
            ps.executeUpdate();
        }
    }

    public void modifier(Caftan c) throws SQLException {
        String sql = "UPDATE caftan SET nom=?, couleur=?, taille=?, prix_jour=?, image=? WHERE id=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getNom());
            ps.setString(2, c.getCouleur());
            ps.setString(3, c.getTaille());
            ps.setDouble(4, c.getPrixJour());
            ps.setString(5, c.getImage());
            ps.setInt(6, c.getId());
            ps.executeUpdate();
        }
    }

    public void supprimer(int id) throws SQLException {
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM caftan WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** Recherche par nom ou couleur. Mot vide = tous les caftans. */
    public List<Caftan> rechercher(String mot) throws SQLException {
        List<Caftan> liste = new ArrayList<>();
        String sql = "SELECT * FROM caftan WHERE nom LIKE ? OR couleur LIKE ? ORDER BY nom";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, "%" + mot + "%");
            ps.setString(2, "%" + mot + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                liste.add(new Caftan(rs.getInt("id"), rs.getString("nom"),
                        rs.getString("couleur"), rs.getString("taille"),
                        rs.getDouble("prix_jour"), rs.getString("image")));
            }
        }
        return liste;
    }
}
