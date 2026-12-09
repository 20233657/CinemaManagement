package com.cinema.bll;

import com.cinema.dal.PhongChieuDAO;
import com.cinema.model.PhongChieu;

import java.util.List;

public class PhongChieuService {

    private final PhongChieuDAO phongChieuDAO = new PhongChieuDAO();

    public List<PhongChieu> getAllPhong() {
        return phongChieuDAO.getAll();
    }

    public PhongChieu getPhongTheoId(int id) {
        return phongChieuDAO.getById(id);
    }

    /**
     * Thêm phòng chiếu mới + tự sinh ghế.
     * Validate: số hàng, số cột phải hợp lệ (>0 và không quá lớn).
     */
    public boolean themPhong(PhongChieu phong) throws Exception {
        if (phong.getTenPhong() == null || phong.getTenPhong().trim().isEmpty()) {
            throw new Exception("Tên phòng không được để trống.");
        }
        if (phong.getSoHang() <= 0 || phong.getSoHang() > 26) {
            throw new Exception("Số hàng ghế phải từ 1 đến 26 (do đặt tên hàng theo chữ cái A-Z).");
        }
        if (phong.getSoCot() <= 0 || phong.getSoCot() > 50) {
            throw new Exception("Số cột ghế phải từ 1 đến 50.");
        }
        return phongChieuDAO.insertWithSeats(phong);
    }

    public boolean capNhatPhong(PhongChieu phong) {
        return phongChieuDAO.update(phong);
    }

    public boolean xoaPhong(int id) {
        return phongChieuDAO.delete(id);
    }
}
