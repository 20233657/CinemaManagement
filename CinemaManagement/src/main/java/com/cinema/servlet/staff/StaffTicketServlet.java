package com.cinema.servlet.staff;

import com.cinema.dao.BookingDAO;
import com.cinema.model.Booking;
import com.cinema.util.QrUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.Map;

/**
 * Xem / in vé + hóa đơn của 1 đơn. Thêm ?download=doc để tải file Word.
 * bookingId nhận cả số (123) lẫn mã vé (CDA000123).
 */
@WebServlet(name = "StaffTicketServlet", urlPatterns = {"/staff/ticket"})
public class StaffTicketServlet extends HttpServlet {

    private final BookingDAO bookingDAO = new BookingDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String raw = req.getParameter("bookingId");
        int id;
        try {
            id = Integer.parseInt(raw.replaceAll("\\D", ""));
        } catch (Exception e) {
            sendNotFound(req, resp);
            return;
        }

        Booking booking = bookingDAO.getById(id);
        if (booking == null) {
            sendNotFound(req, resp);
            return;
        }
        req.setAttribute("booking", booking);
        req.setAttribute("qr", QrUtil.forBooking(booking));

        if ("doc".equals(req.getParameter("download"))) {
            resp.setHeader("Content-Disposition", "attachment; filename=\"Ve_" + booking.getTicketCode() + ".doc\"");
            req.getRequestDispatcher("/views/staff/ticket_doc.jsp").forward(req, resp);
            return;
        }

        // Thông tin tài khoản vừa tạo cho khách (chỉ hiện 1 lần, đúng đơn vừa bán)
        HttpSession session = req.getSession();
        Object flash = session.getAttribute("newAccount");
        if (flash instanceof Map) {
            Map<?, ?> m = (Map<?, ?>) flash;
            if (m.get("bookingId") != null && ((Integer) m.get("bookingId")) == id) {
                req.setAttribute("newAccount", m);
                session.removeAttribute("newAccount");
            }
        }
        req.getRequestDispatcher("/views/staff/ticket.jsp").forward(req, resp);
    }

    private void sendNotFound(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.getSession().setAttribute("staffMsg", "Không tìm thấy đơn / mã vé này.");
        resp.sendRedirect(req.getContextPath() + "/staff/orders");
    }
}
