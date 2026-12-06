package com.roppa.model;

import com.roppa.enums.KategoriProduk;

public class Produk {
    private int idProduk;
    private String namaProduk;
    private KategoriProduk kategori;
    private double harga;
    private boolean aktif;

    public Produk(int idProduk, String namaProduk, KategoriProduk kategori, double harga, boolean aktif) {
        this.idProduk = idProduk;
        this.namaProduk = namaProduk;
        this.kategori = kategori;
        this.harga = harga;
        this.aktif = aktif;
    }

    public int getIdProduk() { return idProduk; }
    public String getNamaProduk() { return namaProduk; }
    public KategoriProduk getKategori() { return kategori; }
    public double getHarga() { return harga; }
    public boolean isAktif() { return aktif; }

    @Override
    public String toString() {
        return namaProduk + " (" + kategori + ") - Rp" + String.format("%,.0f", harga);
    }
}