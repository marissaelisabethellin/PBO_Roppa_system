package com.roppa.model;

import com.roppa.enums.StatusPesanan;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Pesanan {
    private int idPesanan;
    private String nomorPesanan;
    private LocalDateTime waktuPemesanan;
    private StatusPesanan statusPesanan;
    private List<DetailPesanan> daftarDetail;

    public Pesanan(String nomorPesanan) {
        this.nomorPesanan = nomorPesanan;
        this.waktuPemesanan = LocalDateTime.now();
        this.statusPesanan = StatusPesanan.BARU;
        this.daftarDetail = new ArrayList<>();
    }

    public int getIdPesanan() { return idPesanan; }
    public void setIdPesanan(int idPesanan) { this.idPesanan = idPesanan; }
    public String getNomorPesanan() { return nomorPesanan; }
    public LocalDateTime getWaktuPemesanan() { return waktuPemesanan; }
    public void setWaktuPemesanan(LocalDateTime waktuPemesanan) { this.waktuPemesanan = waktuPemesanan; }
    public StatusPesanan getStatusPesanan() { return statusPesanan; }
    public void setStatusPesanan(StatusPesanan statusPesanan) { this.statusPesanan = statusPesanan; }
    public List<DetailPesanan> getDaftarDetail() { return daftarDetail; }

    public void tambahDetail(DetailPesanan detail) {
        this.daftarDetail.add(detail);
    }

    public void hapusDetail(DetailPesanan detail) {
        this.daftarDetail.remove(detail);
    }

    public double hitungTotal() {
        return daftarDetail.stream().mapToDouble(DetailPesanan::hitungSubtotal).sum();
    }
}