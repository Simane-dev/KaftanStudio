package com.kaftanstudio.dao;

import com.kaftanstudio.model.Reservation;
import com.kaftanstudio.util.DBConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReservationDAO {

    /**
     * Vrai si le caftan est libre sur la période demandée.
     * Deux périodes se chevauchent si : debut1 <= fin2 ET fin1 >= debut2.
     * Les réservations annulées sont ignorées.
     */
    public boolean estDisponible(int caftanId, LocalDate debut, LocalDate fin) throws SQLException {
        String sql = "SELECT COUNT(*) FROM reservation "
                   + "WHERE caftan_id=? AND statut='CONFIRMEE' "
                   + "AND date_debut <= ? AND date_fin >= ?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, caftanId);
            ps.setDate(2, Date.valueOf(fin));     // existante.debut <= nouvelle.fin
            ps.setDate(3, Date.valueOf(debut));   // existante.fin  >= nouvelle.debut
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1) == 0;
        }
    }

    public void ajouter(Reservation r) throws SQLException {
        String sql = "INSERT INTO reservation(client_id, caftan_id, date_debut, date_fin, prix_total, statut) "
                   + "VALUES(?,?,?,?,?,'CONFIRMEE')";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, r.getClientId());
            ps.setInt(2, r.getCaftanId());
            ps.setDate(3, Date.valueOf(r.getDateDebut()));
            ps.setDate(4, Date.valueOf(r.getDateFin()));
            ps.setDouble(5, r.getPrixTotal());
            ps.executeUpdate();
        }
    }

    /** On n'efface pas : on change le statut, ce qui garde l'historique. */
    public void annuler(int id) throws SQLException {
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement("UPDATE reservation SET statut='ANNULEE' WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Reservation> historique() throws SQLException {
        List<Reservation> liste = new ArrayList<>();
        String sql = "SELECT r.*, c.nom AS client_nom, k.nom AS caftan_nom "
                   + "FROM reservation r JOIN client c ON r.client_id=c.id "
                   + "JOIN caftan k ON r.caftan_id=k.id ORDER BY r.date_debut DESC";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Reservation r = new Reservation(rs.getInt("id"), rs.getInt("client_id"),
                        rs.getInt("caftan_id"), rs.getDate("date_debut").toLocalDate(),
                        rs.getDate("date_fin").toLocalDate(), rs.getDouble("prix_total"),
                        rs.getString("statut"));
                r.setClientNom(rs.getString("client_nom"));
                r.setCaftanNom(rs.getString("caftan_nom"));
                liste.add(r);
            }
        }
        return liste;
    }
}
