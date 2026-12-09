package com.cinema.servlet.user;

import com.cinema.dao.BookingDAO;
import com.cinema.model.Booking;
import com.cinema.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet(name = "BookingSuccessServlet", urlPatterns = {"/booking/success"})
public class BookingSuccessServlet extends HttpServlet {

    private final BookingDAO bookingDAO = new BookingDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        Booking booking;
        try {
            booking = bookingDAO.getById(Integer.parseInt(req.getParameter("bookingId")));
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        // Chỉ chủ đơn mới xem được
        if (booking == null || booking.getUserId() != user.getUserId()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        req.setAttribute("booking", booking);
        req.getRequestDispatcher("/views/user/booking_success.jsp").forward(req, resp);
    }
}
