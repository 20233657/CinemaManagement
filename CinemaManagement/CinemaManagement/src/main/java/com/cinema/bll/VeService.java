package com.cinema.bll;

import com.cinema.dal.LichChieuDAO;
import com.cinema.dal.VeDAO;
import com.cinema.model.LichChieu;
import com.cinema.model.Ve;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * BLL xử lý toàn bộ nghiệp vụ đặt vé / quản lý vé:
 * - Kiểm tra ghế đã có người đặt chưa trước khi lưu (tránh trùng ghế)
 * - Tính tổng tiền
 * - Validate thông tin khách hàng
 */
public class VeService {

    private final VeDAO veDAO = new VeDAO();
    private final LichChieuDAO lichChieuDAO = new LichChieuDAO();

    public List<Ve> getAllVe() {
        return veDAO.getAll();
    }

    public List<Ve> timKiemVe(String keyword) {
        return veDAO.search(keyword);
    }

    public Ve getVeTheoId(int id) {
        return veDAO.getById(id);
    }

    public double tongDoanhThu() {
        return veDAO.tongDoanhThu();
    }

    public int demTongVe() {
        return veDAO.demTongVe();
    }

    /** Kết quả trả về khi khách đặt nhiều ghế cùng lúc (dùng cho web chính) */
    public static class KetQuaDatVe {
        public int soVeThanhCong;
        public BigDecimal tongTien = BigDecimal.ZERO;
    }

    /**
     * Nghiệp vụ đặt vé cho khách (web chính): đặt nhiều ghế cùng lúc cho 1 suất chiếu.
     * Với mỗi ghế, kiểm tra lại xem đã có người đặt trước chưa (tránh 2 người
     * cùng chọn 1 ghế trong lúc thao tác) trước khi ghi vào CSDL.
     */
    public KetQuaDatVe datVe(int lichChieuId, List<Integer> danhSachGheId, String tenKhach, String sdtKhach) throws Exception {
        if (tenKhach == null || tenKhach.trim().isEmpty()) {
            throw new Exception("Vui lòng nhập tên khách hàng.");
        }
        if (danhSachGheId == null || danhSachGheId.isEmpty()) {
            throw new Exception("Vui lòng chọn ít nhất 1 ghế.");
        }

        LichChieu lichChieu = lichChieuDAO.getById(lichChieuId);
        if (lichChieu == null) {
            throw new Exception("Suất chiếu không tồn tại.");
        }

        KetQuaDatVe ketQua = new KetQuaDatVe();
        for (Integer gheId : danhSachGheId) {
            if (veDAO.isGheDaDat(lichChieuId, gheId)) {
                continue; // ghế vừa bị người khác đặt trước, bỏ qua
            }
            Ve ve = new Ve();
            ve.setLichChieuId(lichChieuId);
            ve.setGheId(gheId);
            ve.setTenKhach(tenKhach.trim());
            ve.setSdtKhach(sdtKhach == null ? "" : sdtKhach.trim());
            ve.setGiaVe(lichChieu.getGiaVe());
            ve.setTrangThai("DA_DAT");
            if (veDAO.insert(ve)) {
                ketQua.soVeThanhCong++;
                ketQua.tongTien = ketQua.tongTien.add(lichChieu.getGiaVe());
            }
        }

        if (ketQua.soVeThanhCong == 0) {
            throw new Exception("Rất tiếc, ghế bạn chọn vừa có người khác đặt trước. Vui lòng chọn lại.");
        }
        return ketQua;
    }

    /**
     * Thêm/sửa vé thủ công từ trang admin.
     * Kiểm tra trùng ghế: nếu ghế đã có người đặt cho đúng suất chiếu này,
     * và đó không phải là chính vé đang sửa, thì báo lỗi.
     */
    public void luuVe(Ve ve, boolean isEdit) throws Exception {
        if (ve.getTenKhach() == null || ve.getTenKhach().trim().isEmpty()) {
            throw new Exception("Vui lòng nhập tên khách hàng.");
        }
        if (ve.getGiaVe() == null || ve.getGiaVe().compareTo(BigDecimal.ZERO) < 0) {
            throw new Exception("Giá vé không hợp lệ.");
        }

        boolean trung = veDAO.isGheDaDat(ve.getLichChieuId(), ve.getGheId());
        if (trung && isEdit) {
            Ve veCu = veDAO.getById(ve.getId());
            if (veCu != null && veCu.getGheId() == ve.getGheId() && veCu.getLichChieuId() == ve.getLichChieuId()) {
                trung = false; // vẫn là ghế cũ của chính vé này
            }
        }
        if (trung) {
            throw new Exception("Ghế này đã có người đặt trong suất chiếu đã chọn!");
        }

        if (isEdit) {
            veDAO.update(ve);
        } else {
            veDAO.insert(ve);
        }
    }

    public boolean xoaVe(int id) {
        return veDAO.delete(id);
    }

    public List<Integer> chuoiThanhDanhSachGheId(String[] gheIdParams) {
        List<Integer> list = new ArrayList<>();
        if (gheIdParams == null) return list;
        for (String s : gheIdParams) {
            try {
                list.add(Integer.parseInt(s));
            } catch (NumberFormatException ignored) {
            }
        }
        return list;
    }
}
