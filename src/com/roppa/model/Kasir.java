package com.roppa.model;

import com.roppa.enums.Peran;

public class Kasir extends Pengguna {
    public Kasir(int idPengguna, String nama, String username, String passwordHash, boolean aktif) {
        super(idPengguna, nama, username, passwordHash, Peran.KASIR, aktif);
    }
}