package com.cinema.dal;

import com.cinema.model.Ghe;
import com.cinema.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GheDAO {

    /** Lấy toàn bộ ghế của 1 phòng, kèm cờ đánh dấu đã đặt hay chưa cho 1 lịch chiếu cụ thể */
    public List<Ghe> getGheTheoPhongVaLichChieu(int phongId, int lichChieuId) {
        List<Ghe> list = new ArrayList<>();
        String sql = "SELECT g.*, " +
                "(SELECT COUNT(*) FROM ve v WHERE v.ghe_id = g.id AND v.lich_chieu_id = ? AND v.trang_thai <> 'DA_HUY') AS da_dat " +
                "FROM ghe g WHERE g.phong_id = ? ORDER BY g.ma_ghe";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, lichChieuId);
            ps.setInt(2, phongId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Ghe g = new Ghe();
                    g.setId(rs.getInt("id"));
                    g.setPhongId(rs.getInt("phong_id"));
                    g.setMaGhe(rs.getString("ma_ghe"));
                    g.setLoaiGhe(rs.getString("loai_ghe"));
                    g.setDaDat(rs.getInt("da_dat") > 0);
                    list.add(g);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Ghe getById(int id) {
        String sql = "SELECT * FROM ghe WHERE id = ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Ghe g = new Ghe();
                    g.setId(rs.getInt("id"));
                    g.setPhongId(rs.getInt("phong_id"));
                    g.setMaGhe(rs.getString("ma_ghe"));
                    g.setLoaiGhe(rs.getString("loai_ghe"));
                    return g;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
