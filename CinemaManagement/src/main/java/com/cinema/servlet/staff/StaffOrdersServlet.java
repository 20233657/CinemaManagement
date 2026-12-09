package com.cinema.servlet.staff;

import com.cinema.dao.BookingDAO;
import com.cinema.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

/** Đơn đã bán tại quầy: in lại vé, hủy đơn (bắt buộc ghi lý do). */
@WebServlet(name = "StaffOrdersServlet", urlPatterns = {"/staff/orders"})
public class StaffOrdersServlet extends HttpServlet {

    private final BookingDAO bookingDAO = new BookingDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("bookings", bookingDAO.getCounterBookings(200));
        req.getRequestDispatcher("/views/staff/orders.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        User user = (User) req.getSession().getAttribute("user");
        String msg;
        try {
            int id = Integer.parseInt(req.getParameter("bookingId"));
            String reason = req.getParameter("reason") == null ? "" : req.getParameter("reason").trim();
            if (reason.length() < 3) {
                msg = "Phải nhập lý do hủy vé.";
            } else {
                if (reason.length() > 200) reason = reason.substring(0, 200);
                boolean ok = bookingDAO.cancelCounterBooking(id, user.getUserId(), reason, user.isAdmin());
                msg = ok ? "Đã hủy đơn #" + id + ", ghế và hàng hóa đã được trả lại."
                         : "Không hủy được đơn #" + id + " (suất chiếu đã bắt đầu hoặc đơn đã hủy). Liên hệ quản trị viên.";
            }
        } catch (NumberFormatException e) {
            msg = "Mã đơn không hợp lệ.";
        }
        req.getSession().setAttribute("staffMsg", msg);
        resp.sendRedirect(req.getContextPath() + "/staff/orders");
    }
}
