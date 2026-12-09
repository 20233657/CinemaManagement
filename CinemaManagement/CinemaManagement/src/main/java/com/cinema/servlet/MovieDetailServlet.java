package com.cinema.servlet;

import com.cinema.bll.LichChieuService;
import com.cinema.bll.PhimService;
import com.cinema.model.LichChieu;
import com.cinema.model.Phim;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "MovieDetailServlet", urlPatterns = {"/phim"})
public class MovieDetailServlet extends HttpServlet {

    private final PhimService phimService = new PhimService();
    private final LichChieuService lichChieuService = new LichChieuService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String idParam = req.getParameter("id");
        if (idParam == null) {
            resp.sendRedirect(req.getContextPath() + "/");
            return;
        }
        int id;
        try {
            id = Integer.parseInt(idParam);
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/");
            return;
        }

        Phim phim = phimService.getPhimTheoId(id);
        if (phim == null) {
            resp.sendRedirect(req.getContextPath() + "/");
            return;
        }

        List<LichChieu> danhSachLichChieu = lichChieuService.getLichChieuTheoPhim(id);

        req.setAttribute("phim", phim);
        req.setAttribute("danhSachLichChieu", danhSachLichChieu);
        req.getRequestDispatcher("/WEB-INF/views/movie_detail.jsp").forward(req, resp);
    }
}
