package com.cinema.dal;

import com.cinema.model.LichChieu;
import com.cinema.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LichChieuDAO {

    private static final String JOIN_SELECT =
            "SELECT lc.*, p.ten_phim, pc.ten_phong FROM lich_chieu lc " +
            "JOIN phim p ON lc.phim_id = p.id " +
            "JOIN phong_chieu pc ON lc.phong_id = pc.id ";

    public List<LichChieu> getAll() {
        List<LichChieu> list = new ArrayList<>();
        String sql = JOIN_SELECT + "ORDER BY lc.ngay_chieu DESC, lc.gio_chieu DESC";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<LichChieu> getByPhimId(int phimId) {
        List<LichChieu> list = new ArrayList<>();
        String sql = JOIN_SELECT + "WHERE lc.phim_id = ? AND lc.ngay_chieu >= CURDATE() ORDER BY lc.ngay_chieu, lc.gio_chieu";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, phimId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public LichChieu getById(int id) {
        String sql = JOIN_SELECT + "WHERE lc.id = ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean insert(LichChieu lc) {
        String sql = "INSERT INTO lich_chieu (phim_id, phong_id, ngay_chieu, gio_chieu, gia_ve) VALUES (?,?,?,?,?)";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bindParams(ps, lc);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(LichChieu lc) {
        String sql = "UPDATE lich_chieu SET phim_id=?, phong_id=?, ngay_chieu=?, gio_chieu=?, gia_ve=? WHERE id=?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bindParams(ps, lc);
            ps.setInt(6, lc.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM lich_chieu WHERE id = ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private void bindParams(PreparedStatement ps, LichChieu lc) throws SQLException {
        ps.setInt(1, lc.getPhimId());
        ps.setInt(2, lc.getPhongId());
        ps.setDate(3, lc.getNgayChieu());
        ps.setTime(4, lc.getGioChieu());
        ps.setBigDecimal(5, lc.getGiaVe());
    }

    private LichChieu mapRow(ResultSet rs) throws SQLException {
        LichChieu lc = new LichChieu();
        lc.setId(rs.getInt("id"));
        lc.setPhimId(rs.getInt("phim_id"));
        lc.setPhongId(rs.getInt("phong_id"));
        lc.setNgayChieu(rs.getDate("ngay_chieu"));
        lc.setGioChieu(rs.getTime("gio_chieu"));
        lc.setGiaVe(rs.getBigDecimal("gia_ve"));
        lc.setTenPhim(rs.getString("ten_phim"));
        lc.setTenPhong(rs.getString("ten_phong"));
        return lc;
    }
}
