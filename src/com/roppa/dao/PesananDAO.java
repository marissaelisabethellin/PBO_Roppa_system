package com.roppa.dao;

import com.roppa.config.DatabaseConnection;
import com.roppa.enums.KategoriProduk;
import com.roppa.enums.StatusPesanan;
import com.roppa.model.DetailPesanan;
import com.roppa.model.Pesanan;
import com.roppa.model.Produk;
import com.roppa.model.RiwayatStatus;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public class PesananDAO {

    public boolean simpanDanKirimPesanan(Pesanan pesanan, int idKasir) throws SQLException {
        if (pesanan == null || pesanan.getDaftarDetail().isEmpty()) {
            throw new IllegalArgumentException("Pesanan harus memiliki minimal satu detail produk.");
        }

        String cekNomorSql = "SELECT COUNT(*) FROM pesanan WHERE nomor_pesanan = ?";
        String insertPesananSql = "INSERT INTO pesanan (nomor_pesanan, waktu_pemesanan, status_pesanan, id_kasir) VALUES (?, ?, ?, ?)";
        String insertDetailSql = "INSERT INTO detail_pesanan (id_pesanan, id_produk, jumlah, harga_satuan, catatan) VALUES (?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement cekStmt = conn.prepareStatement(cekNomorSql)) {
                cekStmt.setString(1, pesanan.getNomorPesanan());
                try (ResultSet rs = cekStmt.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        conn.rollback();
                        return false;
                    }
                }
            }

            int generatedIdPesanan;
            try (PreparedStatement psPesanan = conn.prepareStatement(insertPesananSql, Statement.RETURN_GENERATED_KEYS)) {
                psPesanan.setString(1, pesanan.getNomorPesanan());
                psPesanan.setTimestamp(2, Timestamp.valueOf(pesanan.getWaktuPemesanan()));
                psPesanan.setString(3, StatusPesanan.BARU.name());
                psPesanan.setInt(4, idKasir);
                psPesanan.executeUpdate();

                try (ResultSet keys = psPesanan.getGeneratedKeys()) {
                    if (keys.next()) {
                        generatedIdPesanan = keys.getInt(1);
                        pesanan.setIdPesanan(generatedIdPesanan);
                    } else {
                        conn.rollback();
                        throw new SQLException("Gagal mendapatkan ID pesanan baru.");
                    }
                }
            }

            try (PreparedStatement psDetail = conn.prepareStatement(insertDetailSql)) {
                for (DetailPesanan detail : pesanan.getDaftarDetail()) {
                    psDetail.setInt(1, generatedIdPesanan);
                    psDetail.setInt(2, detail.getProduk().getIdProduk());
                    psDetail.setInt(3, detail.getJumlah());
                    psDetail.setDouble(4, detail.getHargaSatuan());
                    psDetail.setString(5, detail.getCatatan());
                    psDetail.addBatch();
                }
                psDetail.executeBatch();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException closeEx) {
                    // Log bila diperlukan
                }
            }
        }
    }

    public List<Pesanan> ambilAntreanBarista() throws SQLException {
        String sql = """
                SELECT p.id_pesanan, p.nomor_pesanan, p.waktu_pemesanan, p.status_pesanan,
                       dp.id_detail, dp.jumlah, dp.harga_satuan, dp.catatan,
                       pr.id_produk, pr.nama_produk, pr.kategori, pr.harga, pr.aktif
                FROM pesanan p
                JOIN detail_pesanan dp ON p.id_pesanan = dp.id_pesanan
                JOIN produk pr ON dp.id_produk = pr.id_produk
                WHERE p.status_pesanan IN ('BARU', 'DIPROSES')
                ORDER BY p.waktu_pemesanan ASC, dp.id_detail ASC
                """;

        Map<Integer, Pesanan> pesananMap = new LinkedHashMap<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                int idPesanan = rs.getInt("id_pesanan");
                Pesanan pesanan = pesananMap.get(idPesanan);

                if (pesanan == null) {
                    String nomor = rs.getString("nomor_pesanan");
                    StatusPesanan status = StatusPesanan.valueOf(rs.getString("status_pesanan"));

                    pesanan = new Pesanan(nomor);
                    pesanan.setIdPesanan(idPesanan);
                    pesanan.setStatusPesanan(status);
                    pesananMap.put(idPesanan, pesanan);
                }

                Produk produk = new Produk(
                        rs.getInt("id_produk"),
                        rs.getString("nama_produk"),
                        KategoriProduk.valueOf(rs.getString("kategori")),
                        rs.getDouble("harga"),
                        rs.getBoolean("aktif")
                );

                DetailPesanan detail = new DetailPesanan(
                        produk,
                        rs.getInt("jumlah"),
                        rs.getString("catatan")
                );
                pesanan.tambahDetail(detail);
            }
        }

        return new ArrayList<>(pesananMap.values());
    }

    public boolean perbaruiStatusPesanan(int idPesanan, StatusPesanan statusBaru, int idBarista) throws SQLException {
        String selectStatusSql = "SELECT status_pesanan FROM pesanan WHERE id_pesanan = ? FOR UPDATE";
        String updatePesananSql = "UPDATE pesanan SET status_pesanan = ?, id_barista = ? WHERE id_pesanan = ?";
        String insertRiwayatSql = "INSERT INTO riwayat_status (id_pesanan, id_barista, status_lama, status_baru, waktu_perubahan) VALUES (?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            StatusPesanan statusLama;
            try (PreparedStatement selStmt = conn.prepareStatement(selectStatusSql)) {
                selStmt.setInt(1, idPesanan);
                try (ResultSet rs = selStmt.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return false;
                    }
                    statusLama = StatusPesanan.valueOf(rs.getString("status_pesanan"));
                }
            }

            if (statusLama == statusBaru) {
                conn.rollback();
                return false;
            }

            try (PreparedStatement updStmt = conn.prepareStatement(updatePesananSql)) {
                updStmt.setString(1, statusBaru.name());
                updStmt.setInt(2, idBarista);
                updStmt.setInt(3, idPesanan);
                updStmt.executeUpdate();
            }

            LocalDateTime waktuSekarang = LocalDateTime.now();
            try (PreparedStatement rwyStmt = conn.prepareStatement(insertRiwayatSql)) {
                rwyStmt.setInt(1, idPesanan);
                rwyStmt.setInt(2, idBarista);
                rwyStmt.setString(3, statusLama.name());
                rwyStmt.setString(4, statusBaru.name());
                rwyStmt.setTimestamp(5, Timestamp.valueOf(waktuSekarang));
                rwyStmt.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException closeEx) {
                    // Log bila diperlukan
                }
            }
        }
    }

    public List<Pesanan> pantauStatusPesananKasir() throws SQLException {
        String sql = """
                SELECT p.id_pesanan, p.nomor_pesanan, p.waktu_pemesanan, p.status_pesanan,
                       dp.jumlah, dp.harga_satuan, dp.catatan,
                       pr.id_produk, pr.nama_produk, pr.kategori, pr.harga, pr.aktif
                FROM pesanan p
                LEFT JOIN detail_pesanan dp ON p.id_pesanan = dp.id_pesanan
                LEFT JOIN produk pr ON dp.id_produk = pr.id_produk
                WHERE DATE(p.waktu_pemesanan) = CURDATE()
                ORDER BY p.waktu_pemesanan DESC
                """;

        Map<Integer, Pesanan> map = new LinkedHashMap<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                int idPesanan = rs.getInt("id_pesanan");
                Pesanan pesanan = map.get(idPesanan);

                if (pesanan == null) {
                    pesanan = new Pesanan(rs.getString("nomor_pesanan"));
                    pesanan.setIdPesanan(idPesanan);
                    pesanan.setStatusPesanan(StatusPesanan.valueOf(rs.getString("status_pesanan")));
                    map.put(idPesanan, pesanan);
                }

                int idProduk = rs.getInt("id_produk");
                if (!rs.wasNull()) {
                    Produk produk = new Produk(
                            idProduk,
                            rs.getString("nama_produk"),
                            KategoriProduk.valueOf(rs.getString("kategori")),
                            rs.getDouble("harga"),
                            rs.getBoolean("aktif")
                    );
                    pesanan.tambahDetail(new DetailPesanan(produk, rs.getInt("jumlah"), rs.getString("catatan")));
                }
            }
        }

        return new ArrayList<>(map.values());
    }

    public List<RiwayatStatus> ambilRiwayatStatus(int idPesanan) throws SQLException {
        String sql = """
                SELECT id_riwayat, id_pesanan, id_barista, status_lama, status_baru, waktu_perubahan
                FROM riwayat_status
                WHERE id_pesanan = ?
                ORDER BY waktu_perubahan ASC
                """;

        List<RiwayatStatus> list = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idPesanan);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    RiwayatStatus riwayat = new RiwayatStatus(
                            rs.getInt("id_pesanan"),
                            rs.getInt("id_barista"),
                            StatusPesanan.valueOf(rs.getString("status_lama")),
                            StatusPesanan.valueOf(rs.getString("status_baru")),
                            rs.getTimestamp("waktu_perubahan").toLocalDateTime()
                    );
                    riwayat.setIdRiwayat(rs.getInt("id_riwayat"));
                    list.add(riwayat);
                }
            }
        }

        return list;
    }
}