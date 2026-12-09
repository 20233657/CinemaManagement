package com.cinema.servlet;

import com.cinema.dao.MovieDAO;
import com.cinema.dao.ProductDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "HomeController", urlPatterns = {"/HomeController"})
public class HomeController extends HttpServlet {

    private final MovieDAO movieDAO = new MovieDAO();
    private final ProductDAO productDAO = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        com.cinema.util.ShowtimeAutoScheduler.ensureThrottled();
        req.setAttribute("featuredMovies", movieDAO.getHero());
        req.setAttribute("showingMovies", movieDAO.getByStatus("SHOWING"));
        req.setAttribute("comingSoonMovies", movieDAO.getByStatus("COMING_SOON"));
        req.setAttribute("highlightProducts", productDAO.getHighlights());
        req.getRequestDispatcher("/views/user/home.jsp").forward(req, resp);
    }
}
