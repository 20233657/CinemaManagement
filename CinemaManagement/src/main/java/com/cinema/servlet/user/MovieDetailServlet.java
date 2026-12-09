package com.cinema.servlet.user;

import com.cinema.dao.MovieDAO;
import com.cinema.dao.ShowtimeDAO;
import com.cinema.model.Movie;
import com.cinema.model.Showtime;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet(name = "MovieDetailServlet", urlPatterns = {"/movie"})
public class MovieDetailServlet extends HttpServlet {

    private final MovieDAO movieDAO = new MovieDAO();
    private final ShowtimeDAO showtimeDAO = new ShowtimeDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        int movieId = Integer.parseInt(req.getParameter("id"));
        Movie movie = movieDAO.getById(movieId);
        if (movie == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        if ("SHOWING".equals(movie.getStatus())) com.cinema.util.ShowtimeAutoScheduler.ensureThrottled();
        List<Showtime> showtimes = showtimeDAO.getByMovie(movieId);
        // Nhóm suất chiếu theo ngày để hiển thị dạng tab ngày (giống CGV)
        Map<String, List<Showtime>> groupedByDate = new LinkedHashMap<>();
        for (Showtime s : showtimes) {
            String date = s.getShowDate().toString();
            groupedByDate.computeIfAbsent(date, k -> new java.util.ArrayList<>()).add(s);
        }

        req.setAttribute("movie", movie);
        req.setAttribute("groupedByDate", groupedByDate);
        req.getRequestDispatcher("/views/user/movie_detail.jsp").forward(req, resp);
    }
}
