package com.kaftanstudio.dao;

import com.kaftanstudio.model.Client;
import com.kaftanstudio.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClientDAO {

    public void ajouter(Client c) throws SQLException {
        String sql = "INSERT INTO client(nom, telephone, email) VALUES(?,?,?)";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getNom());
            ps.setString(2, c.getTelephone());
            ps.setString(3, c.getEmail());
            ps.executeUpdate();
        }
    }

    public void modifier(Client c) throws SQLException {
        String sql = "UPDATE client SET nom=?, telephone=?, email=? WHERE id=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getNom());
            ps.setString(2, c.getTelephone());
            ps.setString(3, c.getEmail());
            ps.setInt(4, c.getId());
            ps.executeUpdate();
        }
    }

    public void supprimer(int id) throws SQLException {
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM client WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** Recherche par nom ou téléphone. Mot vide = toutes les clientes. */
    public List<Client> rechercher(String mot) throws SQLException {
        List<Client> liste = new ArrayList<>();
        String sql = "SELECT * FROM client WHERE nom LIKE ? OR telephone LIKE ? ORDER BY nom";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, "%" + mot + "%");
            ps.setString(2, "%" + mot + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                liste.add(new Client(rs.getInt("id"), rs.getString("nom"),
                        rs.getString("telephone"), rs.getString("email")));
            }
        }
        return liste;
    }
}
