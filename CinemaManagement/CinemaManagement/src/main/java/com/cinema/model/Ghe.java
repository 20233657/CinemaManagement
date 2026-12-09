package com.cinema.model;

public class Ghe {
    private int id;
    private int phongId;
    private String maGhe;
    private String loaiGhe; // THUONG, VIP
    private boolean daDat; // trạng thái đã đặt hay chưa (dùng khi hiển thị sơ đồ ghế)

    public Ghe() {}

    public Ghe(int id, int phongId, String maGhe, String loaiGhe) {
        this.id = id;
        this.phongId = phongId;
        this.maGhe = maGhe;
        this.loaiGhe = loaiGhe;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getPhongId() { return phongId; }
    public void setPhongId(int phongId) { this.phongId = phongId; }

    public String getMaGhe() { return maGhe; }
    public void setMaGhe(String maGhe) { this.maGhe = maGhe; }

    public String getLoaiGhe() { return loaiGhe; }
    public void setLoaiGhe(String loaiGhe) { this.loaiGhe = loaiGhe; }

    public boolean isDaDat() { return daDat; }
    public void setDaDat(boolean daDat) { this.daDat = daDat; }
}
