package com.cinema.servlet.user;

import com.cinema.dao.MovieDAO;
import com.cinema.model.Movie;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "MovieListServlet", urlPatterns = {"/movies"})
public class MovieListServlet extends HttpServlet {

    private final MovieDAO movieDAO = new MovieDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String keyword = req.getParameter("keyword");
        String status = req.getParameter("status"); // SHOWING / COMING_SOON / null=all

        List<Movie> movies;
        if (keyword != null && !keyword.trim().isEmpty()) {
            movies = movieDAO.search(keyword.trim());
        } else if (status != null && !status.isEmpty()) {
            movies = movieDAO.getByStatus(status);
        } else {
            movies = movieDAO.getAll();
        }

        req.setAttribute("movies", movies);
        req.setAttribute("keyword", keyword);
        req.setAttribute("status", status);
        req.getRequestDispatcher("/views/user/movie_list.jsp").forward(req, resp);
    }
}
