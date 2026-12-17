package com.kaftanstudio.dao;

import com.kaftanstudio.util.DBConnection;
import java.sql.*;
import java.time.LocalDateTime;

public class AuthDAO {
    public int countAdmins() throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM utilisateur");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public boolean emailExists(String email) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT id FROM utilisateur WHERE email = ?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void createAdmin(String email, String passwordHash) throws SQLException {
        String sql = "INSERT INTO utilisateur(email, mot_de_passe) VALUES(?, ?)";

        try (Connection c = DBConnection.getConnection()) {
            c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
            c.setAutoCommit(false);

            try {
                int total;
                try (PreparedStatement count = c.prepareStatement(
                        "SELECT COUNT(*) FROM utilisateur");
                     ResultSet rs = count.executeQuery()) {
                    rs.next();
                    total = rs.getInt(1);
                }

                if (total >= 2) {
                    throw new SQLException("Deux comptes administrateurs maximum sont autorisés.");
                }

                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setString(1, email);
                    ps.setString(2, passwordHash);
                    ps.executeUpdate();
                }

                c.commit();
            } catch (SQLException e) {
                try {
                    c.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        }
    }

    public String getPasswordHash(String email) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT mot_de_passe FROM utilisateur WHERE email = ?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    public void saveResetCode(String email, String codeHash, LocalDateTime expiry) throws SQLException {
        String sql = "UPDATE utilisateur SET code_reset = ?, expiration_code = ?, tentatives_code = 0 WHERE email = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, codeHash);
            ps.setTimestamp(2, Timestamp.valueOf(expiry));
            ps.setString(3, email);
            ps.executeUpdate();
        }
    }

    public boolean validateResetCode(String email, String codeHash) throws SQLException {
        String sql = "SELECT id FROM utilisateur WHERE email = ? AND code_reset = ? "
                + "AND expiration_code > NOW() AND tentatives_code < 5";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, codeHash);
            try (ResultSet rs = ps.executeQuery()) {
                boolean valid = rs.next();
                if (!valid) {
                    try (PreparedStatement update = c.prepareStatement(
                            "UPDATE utilisateur SET tentatives_code = tentatives_code + 1 WHERE email = ?")) {
                        update.setString(1, email);
                        update.executeUpdate();
                    }
                }
                return valid;
            }
        }
    }

    public void updatePassword(String email, String passwordHash) throws SQLException {
        String sql = "UPDATE utilisateur SET mot_de_passe = ?, code_reset = NULL, "
                + "expiration_code = NULL, tentatives_code = 0 WHERE email = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, passwordHash);
            ps.setString(2, email);
            ps.executeUpdate();
        }
    }
}
