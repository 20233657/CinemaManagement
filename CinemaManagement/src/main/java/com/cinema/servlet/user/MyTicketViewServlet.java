package com.cinema.servlet.user;

import com.cinema.dao.BookingDAO;
import com.cinema.model.Booking;
import com.cinema.model.User;
import com.cinema.util.QrUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

/** Khách xem / in vé có mã QR của chính mình. */
@WebServlet(name = "MyTicketViewServlet", urlPatterns = {"/account/ticket"})
public class MyTicketViewServlet extends HttpServlet {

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
        if (booking == null || booking.getUserId() != user.getUserId()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        req.setAttribute("booking", booking);
        req.setAttribute("qr", QrUtil.forBooking(booking));
        req.getRequestDispatcher("/views/user/ticket.jsp").forward(req, resp);
    }
}
