package com.cinema.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Ve {
    private int id;
    private int lichChieuId;
    private int gheId;
    private String tenKhach;
    private String sdtKhach;
    private BigDecimal giaVe;
    private Timestamp ngayDat;
    private String trangThai; // DA_DAT, DA_HUY, DA_THANH_TOAN

    // Các trường bổ sung để hiển thị (join)
    private String tenPhim;
    private String tenPhong;
    private String maGhe;
    private java.sql.Date ngayChieu;
    private java.sql.Time gioChieu;

    public Ve() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getLichChieuId() { return lichChieuId; }
    public void setLichChieuId(int lichChieuId) { this.lichChieuId = lichChieuId; }

    public int getGheId() { return gheId; }
    public void setGheId(int gheId) { this.gheId = gheId; }

    public String getTenKhach() { return tenKhach; }
    public void setTenKhach(String tenKhach) { this.tenKhach = tenKhach; }

    public String getSdtKhach() { return sdtKhach; }
    public void setSdtKhach(String sdtKhach) { this.sdtKhach = sdtKhach; }

    public BigDecimal getGiaVe() { return giaVe; }
    public void setGiaVe(BigDecimal giaVe) { this.giaVe = giaVe; }

    public Timestamp getNgayDat() { return ngayDat; }
    public void setNgayDat(Timestamp ngayDat) { this.ngayDat = ngayDat; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public String getTenPhim() { return tenPhim; }
    public void setTenPhim(String tenPhim) { this.tenPhim = tenPhim; }

    public String getTenPhong() { return tenPhong; }
    public void setTenPhong(String tenPhong) { this.tenPhong = tenPhong; }

    public String getMaGhe() { return maGhe; }
    public void setMaGhe(String maGhe) { this.maGhe = maGhe; }

    public java.sql.Date getNgayChieu() { return ngayChieu; }
    public void setNgayChieu(java.sql.Date ngayChieu) { this.ngayChieu = ngayChieu; }

    public java.sql.Time getGioChieu() { return gioChieu; }
    public void setGioChieu(java.sql.Time gioChieu) { this.gioChieu = gioChieu; }
}
