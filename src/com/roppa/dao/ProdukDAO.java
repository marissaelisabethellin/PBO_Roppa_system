package com.roppa.dao;

import com.roppa.config.DatabaseConnection;
import com.roppa.enums.KategoriProduk;
import com.roppa.model.Produk;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProdukDAO {

    public List<Produk> ambilProdukAktif() throws SQLException {
        String sql = """
                SELECT id_produk, nama_produk, kategori, harga, aktif
                FROM produk
                WHERE aktif = TRUE
                ORDER BY kategori ASC, nama_produk ASC
                """;

        List<Produk> daftar = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                daftar.add(mapRowToProduk(rs));
            }
        }
        return daftar;
    }

    public List<Produk> ambilSemuaProduk() throws SQLException {
        String sql = """
                SELECT id_produk, nama_produk, kategori, harga, aktif
                FROM produk
                ORDER BY id_produk ASC
                """;

        List<Produk> daftar = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                daftar.add(mapRowToProduk(rs));
            }
        }
        return daftar;
    }

    public boolean tambahProduk(String namaProduk, KategoriProduk kategori, double harga) throws SQLException {
        String sql = """
                INSERT INTO produk (nama_produk, kategori, harga, aktif)
                VALUES (?, ?, ?, TRUE)
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, namaProduk.trim());
            stmt.setString(2, kategori.name());
            stmt.setDouble(3, harga);

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean ubahProduk(int idProduk, String namaProduk, KategoriProduk kategori, double harga, boolean aktif) throws SQLException {
        String sql = """
                UPDATE produk
                SET nama_produk = ?, kategori = ?, harga = ?, aktif = ?
                WHERE id_produk = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, namaProduk.trim());
            stmt.setString(2, kategori.name());
            stmt.setDouble(3, harga);
            stmt.setBoolean(4, aktif);
            stmt.setInt(5, idProduk);

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean nonaktifkanProduk(int idProduk) throws SQLException {
        String sql = "UPDATE produk SET aktif = FALSE WHERE id_produk = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idProduk);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean hapusProduk(int idProduk) throws SQLException {
        String sql = "DELETE FROM produk WHERE id_produk = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idProduk);
            return stmt.executeUpdate() > 0;
        }
    }

    private Produk mapRowToProduk(ResultSet rs) throws SQLException {
        return new Produk(
                rs.getInt("id_produk"),
                rs.getString("nama_produk"),
                KategoriProduk.valueOf(rs.getString("kategori")),
                rs.getDouble("harga"),
                rs.getBoolean("aktif")
        );
    }
}