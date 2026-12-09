package com.cinema.model;

public class PhongChieu {
    private int id;
    private String tenPhong;
    private int soHang;
    private int soCot;

    public PhongChieu() {}

    public PhongChieu(int id, String tenPhong, int soHang, int soCot) {
        this.id = id;
        this.tenPhong = tenPhong;
        this.soHang = soHang;
        this.soCot = soCot;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTenPhong() { return tenPhong; }
    public void setTenPhong(String tenPhong) { this.tenPhong = tenPhong; }

    public int getSoHang() { return soHang; }
    public void setSoHang(int soHang) { this.soHang = soHang; }

    public int getSoCot() { return soCot; }
    public void setSoCot(int soCot) { this.soCot = soCot; }

    public int getTongSoGhe() { return soHang * soCot; }
}
