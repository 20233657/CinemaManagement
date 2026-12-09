package com.cinema.dal;

import com.cinema.model.Phim;
import com.cinema.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PhimDAO {

    public List<Phim> getAll() {
        List<Phim> list = new ArrayList<>();
        String sql = "SELECT * FROM phim ORDER BY id DESC";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Phim> getByTrangThai(String trangThai) {
        List<Phim> list = new ArrayList<>();
        String sql = "SELECT * FROM phim WHERE trang_thai = ? ORDER BY ngay_khoi_chieu DESC";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, trangThai);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Phim getById(int id) {
        String sql = "SELECT * FROM phim WHERE id = ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean insert(Phim p) {
        String sql = "INSERT INTO phim (ten_phim, mo_ta, the_loai, dao_dien, dien_vien, thoi_luong, ngay_khoi_chieu, poster_url, trang_thai) VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bindParams(ps, p);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(Phim p) {
        String sql = "UPDATE phim SET ten_phim=?, mo_ta=?, the_loai=?, dao_dien=?, dien_vien=?, thoi_luong=?, ngay_khoi_chieu=?, poster_url=?, trang_thai=? WHERE id=?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bindParams(ps, p);
            ps.setInt(10, p.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM phim WHERE id = ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private void bindParams(PreparedStatement ps, Phim p) throws SQLException {
        ps.setString(1, p.getTenPhim());
        ps.setString(2, p.getMoTa());
        ps.setString(3, p.getTheLoai());
        ps.setString(4, p.getDaoDien());
        ps.setString(5, p.getDienVien());
        ps.setInt(6, p.getThoiLuong());
        ps.setDate(7, p.getNgayKhoiChieu());
        ps.setString(8, p.getPosterUrl());
        ps.setString(9, p.getTrangThai());
    }

    private Phim mapRow(ResultSet rs) throws SQLException {
        Phim p = new Phim();
        p.setId(rs.getInt("id"));
        p.setTenPhim(rs.getString("ten_phim"));
        p.setMoTa(rs.getString("mo_ta"));
        p.setTheLoai(rs.getString("the_loai"));
        p.setDaoDien(rs.getString("dao_dien"));
        p.setDienVien(rs.getString("dien_vien"));
        p.setThoiLuong(rs.getInt("thoi_luong"));
        p.setNgayKhoiChieu(rs.getDate("ngay_khoi_chieu"));
        p.setPosterUrl(rs.getString("poster_url"));
        p.setTrangThai(rs.getString("trang_thai"));
        return p;
    }
}
