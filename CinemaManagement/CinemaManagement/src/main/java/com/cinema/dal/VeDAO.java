package com.cinema.dal;

import com.cinema.model.Ve;
import com.cinema.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VeDAO {

    private static final String JOIN_SELECT =
            "SELECT v.*, p.ten_phim, pc.ten_phong, g.ma_ghe, lc.ngay_chieu, lc.gio_chieu " +
            "FROM ve v " +
            "JOIN lich_chieu lc ON v.lich_chieu_id = lc.id " +
            "JOIN phim p ON lc.phim_id = p.id " +
            "JOIN phong_chieu pc ON lc.phong_id = pc.id " +
            "JOIN ghe g ON v.ghe_id = g.id ";

    public List<Ve> getAll() {
        List<Ve> list = new ArrayList<>();
        String sql = JOIN_SELECT + "ORDER BY v.ngay_dat DESC";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Ve> search(String keyword) {
        List<Ve> list = new ArrayList<>();
        String sql = JOIN_SELECT + "WHERE v.ten_khach LIKE ? OR v.sdt_khach LIKE ? OR p.ten_phim LIKE ? ORDER BY v.ngay_dat DESC";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String kw = "%" + keyword + "%";
            ps.setString(1, kw);
            ps.setString(2, kw);
            ps.setString(3, kw);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Ve getById(int id) {
        String sql = JOIN_SELECT + "WHERE v.id = ?";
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

    /** Kiểm tra ghế đã có ai đặt cho suất chiếu này chưa (trạng thái khác DA_HUY) */
    public boolean isGheDaDat(int lichChieuId, int gheId) {
        String sql = "SELECT COUNT(*) FROM ve WHERE lich_chieu_id = ? AND ghe_id = ? AND trang_thai <> 'DA_HUY'";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, lichChieuId);
            ps.setInt(2, gheId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean insert(Ve v) {
        String sql = "INSERT INTO ve (lich_chieu_id, ghe_id, ten_khach, sdt_khach, gia_ve, trang_thai) VALUES (?,?,?,?,?,?)";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, v.getLichChieuId());
            ps.setInt(2, v.getGheId());
            ps.setString(3, v.getTenKhach());
            ps.setString(4, v.getSdtKhach());
            ps.setBigDecimal(5, v.getGiaVe());
            ps.setString(6, v.getTrangThai() == null ? "DA_DAT" : v.getTrangThai());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(Ve v) {
        String sql = "UPDATE ve SET lich_chieu_id=?, ghe_id=?, ten_khach=?, sdt_khach=?, gia_ve=?, trang_thai=? WHERE id=?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, v.getLichChieuId());
            ps.setInt(2, v.getGheId());
            ps.setString(3, v.getTenKhach());
            ps.setString(4, v.getSdtKhach());
            ps.setBigDecimal(5, v.getGiaVe());
            ps.setString(6, v.getTrangThai());
            ps.setInt(7, v.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM ve WHERE id = ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public double tongDoanhThu() {
        String sql = "SELECT COALESCE(SUM(gia_ve),0) FROM ve WHERE trang_thai <> 'DA_HUY'";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int demTongVe() {
        String sql = "SELECT COUNT(*) FROM ve WHERE trang_thai <> 'DA_HUY'";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private Ve mapRow(ResultSet rs) throws SQLException {
        Ve v = new Ve();
        v.setId(rs.getInt("id"));
        v.setLichChieuId(rs.getInt("lich_chieu_id"));
        v.setGheId(rs.getInt("ghe_id"));
        v.setTenKhach(rs.getString("ten_khach"));
        v.setSdtKhach(rs.getString("sdt_khach"));
        v.setGiaVe(rs.getBigDecimal("gia_ve"));
        v.setNgayDat(rs.getTimestamp("ngay_dat"));
        v.setTrangThai(rs.getString("trang_thai"));
        v.setTenPhim(rs.getString("ten_phim"));
        v.setTenPhong(rs.getString("ten_phong"));
        v.setMaGhe(rs.getString("ma_ghe"));
        v.setNgayChieu(rs.getDate("ngay_chieu"));
        v.setGioChieu(rs.getTime("gio_chieu"));
        return v;
    }
}
