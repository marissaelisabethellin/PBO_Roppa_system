package com.roppa.model;

import com.roppa.enums.Peran;

public abstract class Pengguna {
    private int idPengguna;
    private String nama;
    private String username;
    private String passwordHash;
    private Peran peran;
    private boolean aktif;

    public Pengguna(int idPengguna, String nama, String username, String passwordHash, Peran peran, boolean aktif) {
        this.idPengguna = idPengguna;
        this.nama = nama;
        this.username = username;
        this.passwordHash = passwordHash;
        this.peran = peran;
        this.aktif = aktif;
    }

    public int getIdPengguna() { return idPengguna; }
    public String getNama() { return nama; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public Peran getPeran() { return peran; }
    public boolean isAktif() { return aktif; }
}