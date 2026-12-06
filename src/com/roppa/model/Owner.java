package com.roppa.model;

import com.roppa.enums.Peran;

public class Owner extends Pengguna {
    public Owner(int idPengguna, String nama, String username, String passwordHash, boolean aktif) {
        super(idPengguna, nama, username, passwordHash, Peran.OWNER, aktif);
    }
}