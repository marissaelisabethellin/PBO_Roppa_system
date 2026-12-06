package com.roppa.model;

import com.roppa.enums.StatusPesanan;
import java.time.LocalDateTime;

public class RiwayatStatus {
    private int idRiwayat;
    private int idPesanan;
    private int idBarista;
    private StatusPesanan statusLama;
    private StatusPesanan statusBaru;
    private LocalDateTime waktuPerubahan;

    public RiwayatStatus(int idPesanan, int idBarista, StatusPesanan statusLama, StatusPesanan statusBaru, LocalDateTime waktuPerubahan) {
        this.idPesanan = idPesanan;
        this.idBarista = idBarista;
        this.statusLama = statusLama;
        this.statusBaru = statusBaru;
        this.waktuPerubahan = waktuPerubahan;
    }

    public int getIdRiwayat() { return idRiwayat; }
    public void setIdRiwayat(int idRiwayat) { this.idRiwayat = idRiwayat; }
    public int getIdPesanan() { return idPesanan; }
    public int getIdBarista() { return idBarista; }
    public StatusPesanan getStatusLama() { return statusLama; }
    public StatusPesanan getStatusBaru() { return statusBaru; }
    public LocalDateTime getWaktuPerubahan() { return waktuPerubahan; }
}