package com.cinema.servlet.staff;

import com.cinema.dao.ShowtimeDAO;
import com.cinema.model.Showtime;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Trang chủ quầy bán vé: danh sách suất chiếu còn bán được, nhóm theo ngày. */
@WebServlet(name = "StaffCounterServlet", urlPatterns = {"/staff/counter"})
public class StaffCounterServlet extends HttpServlet {

    private final ShowtimeDAO showtimeDAO = new ShowtimeDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Map<String, List<Showtime>> byDate = new LinkedHashMap<>();
        for (Showtime s : showtimeDAO.getSellable()) {
            byDate.computeIfAbsent(s.getShowDate().toString(), k -> new ArrayList<>()).add(s);
        }
        req.setAttribute("showtimesByDate", byDate);
        req.getRequestDispatcher("/views/staff/counter.jsp").forward(req, resp);
    }
}
