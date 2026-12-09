package com.cinema.bll;

import com.cinema.dal.PhimDAO;
import com.cinema.model.Phim;

import java.util.List;

/**
 * BLL (Business Logic Layer) - Lớp xử lý nghiệp vụ cho Phim.
 * Servlet (Presentation) KHÔNG được gọi thẳng xuống DAL, mà phải thông qua lớp này.
 * Ở đây chứa các validate nghiệp vụ trước khi thao tác dữ liệu.
 */
public class PhimService {

    private final PhimDAO phimDAO = new PhimDAO();

    public List<Phim> getAllPhim() {
        return phimDAO.getAll();
    }

    public List<Phim> getPhimTheoTrangThai(String trangThai) {
        return phimDAO.getByTrangThai(trangThai);
    }

    public Phim getPhimTheoId(int id) {
        return phimDAO.getById(id);
    }

    /**
     * Thêm phim mới, có validate nghiệp vụ:
     * - Tên phim không được rỗng
     * - Thời lượng phải > 0
     */
    public boolean themPhim(Phim phim) throws Exception {
        validatePhim(phim);
        return phimDAO.insert(phim);
    }

    public boolean capNhatPhim(Phim phim) throws Exception {
        validatePhim(phim);
        return phimDAO.update(phim);
    }

    public boolean xoaPhim(int id) {
        return phimDAO.delete(id);
    }

    private void validatePhim(Phim phim) throws Exception {
        if (phim.getTenPhim() == null || phim.getTenPhim().trim().isEmpty()) {
            throw new Exception("Tên phim không được để trống.");
        }
        if (phim.getThoiLuong() <= 0) {
            throw new Exception("Thời lượng phim phải lớn hơn 0 phút.");
        }
    }
}
