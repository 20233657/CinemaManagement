package com.cinema.servlet.admin;

import com.cinema.bll.PhimService;
import com.cinema.model.Phim;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Date;

@WebServlet(name = "AdminMovieServlet", urlPatterns = {"/admin/phim"})
public class AdminMovieServlet extends HttpServlet {

    private final PhimService phimService = new PhimService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "list";

        switch (action) {
            case "new":
                req.getRequestDispatcher("/WEB-INF/views/admin/phim_form.jsp").forward(req, resp);
                break;
            case "edit":
                int idEdit = Integer.parseInt(req.getParameter("id"));
                Phim phim = phimService.getPhimTheoId(idEdit);
                req.setAttribute("phim", phim);
                req.getRequestDispatcher("/WEB-INF/views/admin/phim_form.jsp").forward(req, resp);
                break;
            case "delete":
                int idDelete = Integer.parseInt(req.getParameter("id"));
                phimService.xoaPhim(idDelete);
                resp.sendRedirect(req.getContextPath() + "/admin/phim");
                break;
            default:
                req.setAttribute("danhSachPhim", phimService.getAllPhim());
                req.getRequestDispatcher("/WEB-INF/views/admin/phim_list.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        String idParam = req.getParameter("id");
        boolean isEdit = idParam != null && !idParam.isEmpty();

        Phim phim = new Phim();
        if (isEdit) {
            phim.setId(Integer.parseInt(idParam));
        }
        phim.setTenPhim(req.getParameter("tenPhim"));
        phim.setMoTa(req.getParameter("moTa"));
        phim.setTheLoai(req.getParameter("theLoai"));
        phim.setDaoDien(req.getParameter("daoDien"));
        phim.setDienVien(req.getParameter("dienVien"));
        phim.setThoiLuong(Integer.parseInt(req.getParameter("thoiLuong")));
        phim.setNgayKhoiChieu(Date.valueOf(req.getParameter("ngayKhoiChieu")));
        phim.setPosterUrl(req.getParameter("posterUrl"));
        phim.setTrangThai(req.getParameter("trangThai"));

        try {
            if (isEdit) {
                phimService.capNhatPhim(phim);
            } else {
                phimService.themPhim(phim);
            }
            resp.sendRedirect(req.getContextPath() + "/admin/phim");
        } catch (Exception e) {
            req.setAttribute("loi", e.getMessage());
            req.setAttribute("phim", phim);
            req.getRequestDispatcher("/WEB-INF/views/admin/phim_form.jsp").forward(req, resp);
        }
    }
}
