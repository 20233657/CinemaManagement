package com.cinema.dal;

import com.cinema.model.PhongChieu;
import com.cinema.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PhongChieuDAO {

    public List<PhongChieu> getAll() {
        List<PhongChieu> list = new ArrayList<>();
        String sql = "SELECT * FROM phong_chieu ORDER BY id";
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

    public PhongChieu getById(int id) {
        String sql = "SELECT * FROM phong_chieu WHERE id = ?";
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

    /** Thêm phòng chiếu và tự động sinh ghế theo số hàng/cột */
    public boolean insertWithSeats(PhongChieu p) {
        String sqlPhong = "INSERT INTO phong_chieu (ten_phong, so_hang, so_cot) VALUES (?,?,?)";
        String sqlGhe = "INSERT INTO ghe (phong_id, ma_ghe, loai_ghe) VALUES (?,?,?)";
        try (Connection con = DBUtil.getConnection()) {
            con.setAutoCommit(false);
            int newId;
            try (PreparedStatement ps = con.prepareStatement(sqlPhong, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, p.getTenPhong());
                ps.setInt(2, p.getSoHang());
                ps.setInt(3, p.getSoCot());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    newId = keys.getInt(1);
                }
            }
            try (PreparedStatement ps = con.prepareStatement(sqlGhe)) {
                for (int h = 1; h <= p.getSoHang(); h++) {
                    char hangChar = (char) ('A' + h - 1);
                    for (int c = 1; c <= p.getSoCot(); c++) {
                        ps.setInt(1, newId);
                        ps.setString(2, hangChar + String.valueOf(c));
                        ps.setString(3, h > p.getSoHang() - 2 ? "VIP" : "THUONG");
                        ps.addBatch();
                    }
                }
                ps.executeBatch();
            }
            con.commit();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(PhongChieu p) {
        String sql = "UPDATE phong_chieu SET ten_phong=? WHERE id=?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getTenPhong());
            ps.setInt(2, p.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM phong_chieu WHERE id = ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private PhongChieu mapRow(ResultSet rs) throws SQLException {
        PhongChieu p = new PhongChieu();
        p.setId(rs.getInt("id"));
        p.setTenPhong(rs.getString("ten_phong"));
        p.setSoHang(rs.getInt("so_hang"));
        p.setSoCot(rs.getInt("so_cot"));
        return p;
    }
}
