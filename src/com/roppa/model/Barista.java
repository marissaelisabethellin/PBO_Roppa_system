package com.roppa.model;

import com.roppa.enums.Peran;

public class Barista extends Pengguna {
    public Barista(int idPengguna, String nama, String username, String passwordHash, boolean aktif) {
        super(idPengguna, nama, username, passwordHash, Peran.BARISTA, aktif);
    }
}