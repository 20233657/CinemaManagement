package com.cinema.servlet;

import com.cinema.bll.GheService;
import com.cinema.bll.LichChieuService;
import com.cinema.bll.VeService;
import com.cinema.model.Ghe;
import com.cinema.model.LichChieu;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Presentation Layer: chỉ điều phối request/response và forward JSP.
 * Toàn bộ nghiệp vụ đặt vé (kiểm tra trùng ghế, tính tiền...) nằm ở VeService (BLL).
 */
@WebServlet(name = "BookingServlet", urlPatterns = {"/datve"})
public class BookingServlet extends HttpServlet {

    private final LichChieuService lichChieuService = new LichChieuService();
    private final GheService gheService = new GheService();
    private final VeService veService = new VeService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String idParam = req.getParameter("lichchieu");
        if (idParam == null) {
            resp.sendRedirect(req.getContextPath() + "/");
            return;
        }
        int lichChieuId;
        try {
            lichChieuId = Integer.parseInt(idParam);
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/");
            return;
        }

        LichChieu lichChieu = lichChieuService.getLichChieuTheoId(lichChieuId);
        if (lichChieu == null) {
            resp.sendRedirect(req.getContextPath() + "/");
            return;
        }

        List<Ghe> danhSachGhe = gheService.getGheTheoPhongVaLichChieu(lichChieu.getPhongId(), lichChieuId);

        req.setAttribute("lichChieu", lichChieu);
        req.setAttribute("danhSachGhe", danhSachGhe);
        req.getRequestDispatcher("/WEB-INF/views/booking.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String lichChieuIdParam = req.getParameter("lichChieuId");
        String[] gheIds = req.getParameterValues("gheId");
        String tenKhach = req.getParameter("tenKhach");
        String sdtKhach = req.getParameter("sdtKhach");

        int lichChieuId;
        try {
            lichChieuId = Integer.parseInt(lichChieuIdParam);
        } catch (Exception e) {
            resp.sendRedirect(req.getContextPath() + "/");
            return;
        }

        try {
            VeService.KetQuaDatVe ketQua = veService.datVe(
                    lichChieuId,
                    veService.chuoiThanhDanhSachGheId(gheIds),
                    tenKhach,
                    sdtKhach
            );

            LichChieu lichChieu = lichChieuService.getLichChieuTheoId(lichChieuId);
            req.setAttribute("lichChieu", lichChieu);
            req.setAttribute("soVeDaDat", ketQua.soVeThanhCong);
            req.setAttribute("tenKhach", tenKhach);
            req.setAttribute("tongTien", ketQua.tongTien);
            req.getRequestDispatcher("/WEB-INF/views/booking_success.jsp").forward(req, resp);

        } catch (Exception e) {
            req.setAttribute("loi", e.getMessage());
            doGet(req, resp);
        }
    }
}
