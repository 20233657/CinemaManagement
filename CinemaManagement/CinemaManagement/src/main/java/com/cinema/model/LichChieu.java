package com.cinema.model;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Time;

public class LichChieu {
    private int id;
    private int phimId;
    private int phongId;
    private Date ngayChieu;
    private Time gioChieu;
    private BigDecimal giaVe;

    // Các trường bổ sung để hiển thị (join)
    private String tenPhim;
    private String tenPhong;

    public LichChieu() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getPhimId() { return phimId; }
    public void setPhimId(int phimId) { this.phimId = phimId; }

    public int getPhongId() { return phongId; }
    public void setPhongId(int phongId) { this.phongId = phongId; }

    public Date getNgayChieu() { return ngayChieu; }
    public void setNgayChieu(Date ngayChieu) { this.ngayChieu = ngayChieu; }

    public Time getGioChieu() { return gioChieu; }
    public void setGioChieu(Time gioChieu) { this.gioChieu = gioChieu; }

    public BigDecimal getGiaVe() { return giaVe; }
    public void setGiaVe(BigDecimal giaVe) { this.giaVe = giaVe; }

    public String getTenPhim() { return tenPhim; }
    public void setTenPhim(String tenPhim) { this.tenPhim = tenPhim; }

    public String getTenPhong() { return tenPhong; }
    public void setTenPhong(String tenPhong) { this.tenPhong = tenPhong; }
}
