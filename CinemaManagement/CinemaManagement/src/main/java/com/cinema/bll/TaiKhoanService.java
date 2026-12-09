package com.cinema.bll;

import com.cinema.dal.TaiKhoanDAO;
import com.cinema.model.TaiKhoan;

public class TaiKhoanService {

    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();

    /**
     * Xử lý nghiệp vụ đăng nhập admin.
     * (Có thể mở rộng: kiểm tra khóa tài khoản, mã hóa mật khẩu BCrypt, v.v.)
     */
    public TaiKhoan dangNhap(String username, String password) throws Exception {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new Exception("Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.");
        }
        TaiKhoan tk = taiKhoanDAO.kiemTraDangNhap(username.trim(), password);
        if (tk == null) {
            throw new Exception("Sai tên đăng nhập hoặc mật khẩu!");
        }
        return tk;
    }
}
