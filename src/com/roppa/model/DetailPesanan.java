package com.roppa.model;

public class DetailPesanan {
    private int idDetail;
    private Produk produk;
    private int jumlah;
    private double hargaSatuan;
    private String catatan;

    public DetailPesanan(Produk produk, int jumlah, String catatan) {
        this.produk = produk;
        this.jumlah = jumlah;
        this.hargaSatuan = produk.getHarga();
        this.catatan = catatan;
    }

    public int getIdDetail() { return idDetail; }
    public void setIdDetail(int idDetail) { this.idDetail = idDetail; }
    public Produk getProduk() { return produk; }
    public int getJumlah() { return jumlah; }
    public double getHargaSatuan() { return hargaSatuan; }
    public String getCatatan() { return catatan; }

    public double hitungSubtotal() {
        return this.jumlah * this.hargaSatuan;
    }
}