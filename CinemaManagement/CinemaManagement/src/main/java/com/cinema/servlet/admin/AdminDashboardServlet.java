package com.cinema.servlet.admin;

import com.cinema.bll.LichChieuService;
import com.cinema.bll.PhimService;
import com.cinema.bll.VeService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "AdminDashboardServlet", urlPatterns = {"/admin/dashboard"})
public class AdminDashboardServlet extends HttpServlet {

    private final PhimService phimService = new PhimService();
    private final LichChieuService lichChieuService = new LichChieuService();
    private final VeService veService = new VeService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("tongSoPhim", phimService.getAllPhim().size());
        req.setAttribute("tongSoLichChieu", lichChieuService.getAllLichChieu().size());
        req.setAttribute("tongSoVe", veService.demTongVe());
        req.setAttribute("tongDoanhThu", veService.tongDoanhThu());

        req.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(req, resp);
    }
}
