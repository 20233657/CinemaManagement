package com.cinema.model;

import java.sql.Date;

public class Phim {
    private int id;
    private String tenPhim;
    private String moTa;
    private String theLoai;
    private String daoDien;
    private String dienVien;
    private int thoiLuong;
    private Date ngayKhoiChieu;
    private String posterUrl;
    private String trangThai; // DANG_CHIEU, SAP_CHIEU, NGUNG_CHIEU

    public Phim() {
    }

    public Phim(int id, String tenPhim, String moTa, String theLoai, String daoDien, String dienVien,
                int thoiLuong, Date ngayKhoiChieu, String posterUrl, String trangThai) {
        this.id = id;
        this.tenPhim = tenPhim;
        this.moTa = moTa;
        this.theLoai = theLoai;
        this.daoDien = daoDien;
        this.dienVien = dienVien;
        this.thoiLuong = thoiLuong;
        this.ngayKhoiChieu = ngayKhoiChieu;
        this.posterUrl = posterUrl;
        this.trangThai = trangThai;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTenPhim() { return tenPhim; }
    public void setTenPhim(String tenPhim) { this.tenPhim = tenPhim; }

    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    public String getTheLoai() { return theLoai; }
    public void setTheLoai(String theLoai) { this.theLoai = theLoai; }

    public String getDaoDien() { return daoDien; }
    public void setDaoDien(String daoDien) { this.daoDien = daoDien; }

    public String getDienVien() { return dienVien; }
    public void setDienVien(String dienVien) { this.dienVien = dienVien; }

    public int getThoiLuong() { return thoiLuong; }
    public void setThoiLuong(int thoiLuong) { this.thoiLuong = thoiLuong; }

    public Date getNgayKhoiChieu() { return ngayKhoiChieu; }
    public void setNgayKhoiChieu(Date ngayKhoiChieu) { this.ngayKhoiChieu = ngayKhoiChieu; }

    public String getPosterUrl() { return posterUrl; }
    public void setPosterUrl(String posterUrl) { this.posterUrl = posterUrl; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
}
