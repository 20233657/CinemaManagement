package com.cinema.servlet.user;

import com.cinema.dao.BookingDAO;
import com.cinema.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

/** Lịch sử đặt vé của khách hàng - yêu cầu đăng nhập */
@WebServlet(name = "MyTicketsServlet", urlPatterns = {"/account/tickets"})
public class MyTicketsServlet extends HttpServlet {

    private final BookingDAO bookingDAO = new BookingDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        req.setAttribute("bookings", bookingDAO.getByUser(user.getUserId()));
        req.getRequestDispatcher("/views/user/my_tickets.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        int bookingId = Integer.parseInt(req.getParameter("bookingId"));
        bookingDAO.cancelBooking(bookingId, user.getUserId());
        resp.sendRedirect(req.getContextPath() + "/account/tickets");
    }
}
