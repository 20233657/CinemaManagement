package com.cinema.servlet;

import com.cinema.bll.PhimService;
import com.cinema.model.Phim;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "HomeServlet", urlPatterns = {"", "/", "/trang-chu"})
public class HomeServlet extends HttpServlet {

    private final PhimService phimService = new PhimService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        List<Phim> dangChieu = phimService.getPhimTheoTrangThai("DANG_CHIEU");
        List<Phim> sapChieu = phimService.getPhimTheoTrangThai("SAP_CHIEU");

        req.setAttribute("dangChieu", dangChieu);
        req.setAttribute("sapChieu", sapChieu);
        req.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(req, resp);
    }
}
