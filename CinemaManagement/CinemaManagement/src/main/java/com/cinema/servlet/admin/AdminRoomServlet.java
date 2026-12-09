package com.cinema.servlet.admin;

import com.cinema.bll.PhongChieuService;
import com.cinema.model.PhongChieu;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "AdminRoomServlet", urlPatterns = {"/admin/phong"})
public class AdminRoomServlet extends HttpServlet {

    private final PhongChieuService phongService = new PhongChieuService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "list";

        switch (action) {
            case "new":
                req.getRequestDispatcher("/WEB-INF/views/admin/phong_form.jsp").forward(req, resp);
                break;
            case "delete":
                int idDelete = Integer.parseInt(req.getParameter("id"));
                phongService.xoaPhong(idDelete);
                resp.sendRedirect(req.getContextPath() + "/admin/phong");
                break;
            default:
                req.setAttribute("danhSachPhong", phongService.getAllPhong());
                req.getRequestDispatcher("/WEB-INF/views/admin/phong_list.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        PhongChieu p = new PhongChieu();
        p.setTenPhong(req.getParameter("tenPhong"));
        p.setSoHang(Integer.parseInt(req.getParameter("soHang")));
        p.setSoCot(Integer.parseInt(req.getParameter("soCot")));

        try {
            phongService.themPhong(p);
            resp.sendRedirect(req.getContextPath() + "/admin/phong");
        } catch (Exception e) {
            req.setAttribute("loi", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/admin/phong_form.jsp").forward(req, resp);
        }
    }
}
