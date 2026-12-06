package com.roppa.dao;

import com.roppa.config.DatabaseConnection;
import com.roppa.enums.Peran;
import com.roppa.model.Barista;
import com.roppa.model.Kasir;
import com.roppa.model.Owner;
import com.roppa.model.Pengguna;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PenggunaDAO {

    public static String hashPassword(String plainPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedHash = digest.digest(plainPassword.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder(2 * encodedHash.length);
            for (byte b : encodedHash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Algoritma SHA-256 tidak tersedia.", e);
        }
    }

    public Pengguna login(String username, String passwordPolos) throws SQLException {
        String sql = """
                SELECT id_pengguna, nama, username, password_hash, peran, aktif
                FROM pengguna
                WHERE username = ? AND password_hash = ? AND aktif = TRUE
                """;

        String hashedInput = hashPassword(passwordPolos);

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username.trim());
            stmt.setString(2, hashedInput);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToPengguna(rs);
                }
            }
        }
        return null;
    }

    public boolean tambahPengguna(String nama, String username, String passwordPolos, Peran peran) throws SQLException {
        String sql = """
                INSERT INTO pengguna (nama, username, password_hash, peran, aktif)
                VALUES (?, ?, ?, ?, TRUE)
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nama.trim());
            stmt.setString(2, username.trim());
            stmt.setString(3, hashPassword(passwordPolos));
            stmt.setString(4, peran.name());

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean perbaruiPengguna(int idPengguna, String nama, Peran peran, boolean aktif) throws SQLException {
        String sql = """
                UPDATE pengguna
                SET nama = ?, peran = ?, aktif = ?
                WHERE id_pengguna = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nama.trim());
            stmt.setString(2, peran.name());
            stmt.setBoolean(3, aktif);
            stmt.setInt(4, idPengguna);

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean nonaktifkanPengguna(int idPengguna) throws SQLException {
        String sql = "UPDATE pengguna SET aktif = FALSE WHERE id_pengguna = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idPengguna);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean hapusPengguna(int idPengguna) throws SQLException {
        String sql = "DELETE FROM pengguna WHERE id_pengguna = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idPengguna);
            return stmt.executeUpdate() > 0;
        }
    }

    public List<Pengguna> ambilSemuaPengguna() throws SQLException {
        String sql = """
                SELECT id_pengguna, nama, username, password_hash, peran, aktif
                FROM pengguna
                ORDER BY id_pengguna ASC
                """;

        List<Pengguna> daftar = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                daftar.add(mapRowToPengguna(rs));
            }
        }
        return daftar;
    }

    private Pengguna mapRowToPengguna(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_pengguna");
        String nama = rs.getString("nama");
        String username = rs.getString("username");
        String passwordHash = rs.getString("password_hash");
        Peran peran = Peran.valueOf(rs.getString("peran"));
        boolean aktif = rs.getBoolean("aktif");

        return switch (peran) {
            case OWNER -> new Owner(id, nama, username, passwordHash, aktif);
            case KASIR -> new Kasir(id, nama, username, passwordHash, aktif);
            case BARISTA -> new Barista(id, nama, username, passwordHash, aktif);
        };
    }

    public boolean pastikanOwnerAwal(String nama, String username, String passwordPolos) throws SQLException {
        String cekOwnerSql = "SELECT COUNT(*) FROM pengguna WHERE peran = 'OWNER'";
        String cekUserSql = "SELECT id_pengguna FROM pengguna WHERE username = ?";
        String insertSql = "INSERT INTO pengguna (nama, username, password_hash, peran, aktif) VALUES (?, ?, ?, 'OWNER', TRUE)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement cekOwnerStmt = conn.prepareStatement(cekOwnerSql);
             ResultSet rsOwner = cekOwnerStmt.executeQuery()) {

            if (rsOwner.next() && rsOwner.getInt(1) > 0) {
                return false;
            }

            String targetUser = username.trim();
            try (PreparedStatement cekUserStmt = conn.prepareStatement(cekUserSql)) {
                cekUserStmt.setString(1, targetUser);
                try (ResultSet rsUser = cekUserStmt.executeQuery()) {
                    if (rsUser.next()) {
                        targetUser = targetUser + "_owner";
                    }
                }
            }

            try (PreparedStatement insStmt = conn.prepareStatement(insertSql)) {
                insStmt.setString(1, nama.trim());
                insStmt.setString(2, targetUser);
                insStmt.setString(3, hashPassword(passwordPolos));
                return insStmt.executeUpdate() > 0;
            }
        }
    }
}