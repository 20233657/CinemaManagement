package com.cinema.servlet.admin;

import com.cinema.bll.LichChieuService;
import com.cinema.bll.PhimService;
import com.cinema.bll.PhongChieuService;
import com.cinema.model.LichChieu;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Time;

@WebServlet(name = "AdminShowtimeServlet", urlPatterns = {"/admin/lichchieu"})
public class AdminShowtimeServlet extends HttpServlet {

    private final LichChieuService lichChieuService = new LichChieuService();
    private final PhimService phimService = new PhimService();
    private final PhongChieuService phongService = new PhongChieuService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "list";

        switch (action) {
            case "new":
                req.setAttribute("danhSachPhim", phimService.getAllPhim());
                req.setAttribute("danhSachPhong", phongService.getAllPhong());
                req.getRequestDispatcher("/WEB-INF/views/admin/lichchieu_form.jsp").forward(req, resp);
                break;
            case "edit":
                int idEdit = Integer.parseInt(req.getParameter("id"));
                req.setAttribute("lichChieu", lichChieuService.getLichChieuTheoId(idEdit));
                req.setAttribute("danhSachPhim", phimService.getAllPhim());
                req.setAttribute("danhSachPhong", phongService.getAllPhong());
                req.getRequestDispatcher("/WEB-INF/views/admin/lichchieu_form.jsp").forward(req, resp);
                break;
            case "delete":
                int idDelete = Integer.parseInt(req.getParameter("id"));
                lichChieuService.xoaLichChieu(idDelete);
                resp.sendRedirect(req.getContextPath() + "/admin/lichchieu");
                break;
            default:
                req.setAttribute("danhSachLichChieu", lichChieuService.getAllLichChieu());
                req.getRequestDispatcher("/WEB-INF/views/admin/lichchieu_list.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        String idParam = req.getParameter("id");
        boolean isEdit = idParam != null && !idParam.isEmpty();

        LichChieu lc = new LichChieu();
        if (isEdit) {
            lc.setId(Integer.parseInt(idParam));
        }
        lc.setPhimId(Integer.parseInt(req.getParameter("phimId")));
        lc.setPhongId(Integer.parseInt(req.getParameter("phongId")));
        lc.setNgayChieu(Date.valueOf(req.getParameter("ngayChieu")));
        lc.setGioChieu(Time.valueOf(req.getParameter("gioChieu") + ":00"));
        lc.setGiaVe(new BigDecimal(req.getParameter("giaVe")));

        try {
            if (isEdit) {
                lichChieuService.capNhatLichChieu(lc);
            } else {
                lichChieuService.themLichChieu(lc);
            }
            resp.sendRedirect(req.getContextPath() + "/admin/lichchieu");
        } catch (Exception e) {
            req.setAttribute("loi", e.getMessage());
            req.setAttribute("lichChieu", lc);
            req.setAttribute("danhSachPhim", phimService.getAllPhim());
            req.setAttribute("danhSachPhong", phongService.getAllPhong());
            req.getRequestDispatcher("/WEB-INF/views/admin/lichchieu_form.jsp").forward(req, resp);
        }
    }
}
