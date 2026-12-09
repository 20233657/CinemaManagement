package com.cinema.servlet.user;

import com.cinema.dao.BookingDAO;
import com.cinema.model.User;
import com.cinema.util.CartUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Xác nhận đặt vé online sau khi chọn ghế (và bắp nước) - yêu cầu đăng nhập */
@WebServlet(name = "BookingServlet", urlPatterns = {"/booking/confirm"})
public class BookingServlet extends HttpServlet {

    private final BookingDAO bookingDAO = new BookingDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession();
        User user = (User) session.getAttribute("user");

        int showtimeId;
        try {
            showtimeId = Integer.parseInt(req.getParameter("showtimeId"));
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        String back = req.getContextPath() + "/booking/seats?showtimeId=" + showtimeId;

        String[] seatIdParams = req.getParameterValues("seatIds");
        if (seatIdParams == null || seatIdParams.length == 0) {
            session.setAttribute("bookingError", "Vui lòng chọn ít nhất 1 ghế.");
            resp.sendRedirect(back);
            return;
        }
        List<Integer> seatIds = new ArrayList<>();
        try {
            for (String sid : seatIdParams) seatIds.add(Integer.parseInt(sid));
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        Map<Integer, Integer> items = CartUtil.parseItems(req);

        int result = bookingDAO.createBooking(user.getUserId(), showtimeId, seatIds, items);

        if (result > 0) {
            resp.sendRedirect(req.getContextPath() + "/booking/success?bookingId=" + result);
            return;
        }
        String msg;
        switch (result) {
            case BookingDAO.SEAT_TAKEN: msg = "Rất tiếc, một số ghế bạn chọn vừa được người khác đặt mất. Vui lòng chọn lại."; break;
            case BookingDAO.OUT_OF_STOCK: msg = "Có sản phẩm đã hết hàng hoặc ngừng bán. Vui lòng chọn lại."; break;
            case BookingDAO.NOT_SELLABLE: msg = "Suất chiếu này đã đóng bán vé online."; break;
            case BookingDAO.INVALID: msg = "Dữ liệu đặt vé không hợp lệ."; break;
            default: msg = "Đặt vé thất bại, vui lòng thử lại.";
        }
        session.setAttribute("bookingError", msg);
        resp.sendRedirect(back);
    }
}
