package com.cinema.bll;

import com.cinema.dal.LichChieuDAO;
import com.cinema.model.LichChieu;

import java.math.BigDecimal;
import java.util.List;

public class LichChieuService {

    private final LichChieuDAO lichChieuDAO = new LichChieuDAO();

    public List<LichChieu> getAllLichChieu() {
        return lichChieuDAO.getAll();
    }

    public List<LichChieu> getLichChieuTheoPhim(int phimId) {
        return lichChieuDAO.getByPhimId(phimId);
    }

    public LichChieu getLichChieuTheoId(int id) {
        return lichChieuDAO.getById(id);
    }

    /**
     * Thêm lịch chiếu mới, validate nghiệp vụ:
     * - Phải chọn phim, chọn phòng
     * - Giá vé phải > 0
     */
    public boolean themLichChieu(LichChieu lc) throws Exception {
        validateLichChieu(lc);
        return lichChieuDAO.insert(lc);
    }

    public boolean capNhatLichChieu(LichChieu lc) throws Exception {
        validateLichChieu(lc);
        return lichChieuDAO.update(lc);
    }

    public boolean xoaLichChieu(int id) {
        return lichChieuDAO.delete(id);
    }

    private void validateLichChieu(LichChieu lc) throws Exception {
        if (lc.getPhimId() <= 0) {
            throw new Exception("Vui lòng chọn phim.");
        }
        if (lc.getPhongId() <= 0) {
            throw new Exception("Vui lòng chọn phòng chiếu.");
        }
        if (lc.getGiaVe() == null || lc.getGiaVe().compareTo(BigDecimal.ZERO) <= 0) {
            throw new Exception("Giá vé phải lớn hơn 0.");
        }
    }
}
