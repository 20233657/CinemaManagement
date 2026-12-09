package com.cinema.servlet.admin;

import com.cinema.dao.BookingDAO;
import com.cinema.dao.MovieDAO;
import com.cinema.dao.UserDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "AdminDashboardServlet", urlPatterns = {"/admin/dashboard"})
public class AdminDashboardServlet extends HttpServlet {

    private final BookingDAO bookingDAO = new BookingDAO();
    private final MovieDAO movieDAO = new MovieDAO();
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("totalRevenue", bookingDAO.getTotalRevenue());
        req.setAttribute("totalTickets", bookingDAO.getTotalTicketsSold());
        req.setAttribute("totalMovies", movieDAO.getAll().size());
        req.setAttribute("totalCustomers", userDAO.getAllCustomers().size());
        req.setAttribute("recentBookings", bookingDAO.getAll());
        req.getRequestDispatcher("/views/admin/dashboard.jsp").forward(req, resp);
    }
}
