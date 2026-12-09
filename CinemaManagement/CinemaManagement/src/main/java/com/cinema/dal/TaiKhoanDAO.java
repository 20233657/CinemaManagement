package com.cinema.dal;

import com.cinema.model.TaiKhoan;
import com.cinema.util.DBUtil;

import java.sql.*;

public class TaiKhoanDAO {

    public TaiKhoan kiemTraDangNhap(String username, String password) {
        String sql = "SELECT * FROM tai_khoan WHERE username = ? AND password = ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    TaiKhoan tk = new TaiKhoan();
                    tk.setId(rs.getInt("id"));
                    tk.setUsername(rs.getString("username"));
                    tk.setPassword(rs.getString("password"));
                    tk.setHoTen(rs.getString("ho_ten"));
                    tk.setVaiTro(rs.getString("vai_tro"));
                    return tk;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
