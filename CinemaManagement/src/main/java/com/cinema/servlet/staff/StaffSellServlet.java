package com.cinema.servlet.staff;

import com.cinema.dao.BookingDAO;
import com.cinema.dao.SeatDAO;
import com.cinema.dao.UserDAO;
import com.cinema.model.User;
import com.cinema.util.CartUtil;
import com.cinema.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Nhân viên bán vé tại quầy. Có 3 cách xử lý khách:
 *   WALKIN   - khách không tạo tài khoản: bán vé và in luôn
 *   EXISTING - khách đã có tài khoản: gắn vé vào tài khoản đó
 *   NEW      - khách muốn tạo tài khoản: nhân viên tạo tài khoản rồi gắn vé vào
 */
@WebServlet(name = "StaffSellServlet", urlPatterns = {"/staff/sell"})
public class StaffSellServlet extends HttpServlet {

    private final BookingDAO bookingDAO = new BookingDAO();
    private final SeatDAO seatDAO = new SeatDAO();
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();
        User staff = (User) session.getAttribute("user");

        int showtimeId;
        try {
            showtimeId = Integer.parseInt(req.getParameter("showtimeId"));
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        String back = req.getContextPath() + "/staff/seats?showtimeId=" + showtimeId;

        // ----- 1. Ghế -----
        String[] seatParams = req.getParameterValues("seatIds");
        if (seatParams == null || seatParams.length == 0) {
            fail(session, resp, back, "Vui lòng chọn ít nhất 1 ghế.");
            return;
        }
        List<Integer> seatIds = new ArrayList<>();
        try {
            for (String sid : seatParams) seatIds.add(Integer.parseInt(sid));
        } catch (NumberFormatException e) {
            fail(session, resp, back, "Dữ liệu ghế không hợp lệ.");
            return;
        }
        Set<Integer> booked = seatDAO.getBookedSeatIds(showtimeId);
        for (int id : seatIds) {
            if (booked.contains(id)) {
                fail(session, resp, back, "Có ghế vừa được bán. Vui lòng chọn lại.");
                return;
            }
        }

        // ----- 2. Hình thức thanh toán -----
        String payment = req.getParameter("paymentMethod");
        if (!"CASH".equals(payment) && !"CARD".equals(payment) && !"TRANSFER".equals(payment)) payment = "CASH";

        // ----- 3. Khách hàng -----
        String mode = req.getParameter("mode");
        Integer userId = null;
        String guestName = null;
        String guestPhone = null;
        Map<String, Object> newAccount = null;

        if ("EXISTING".equals(mode)) {
            User customer = null;
            try {
                customer = userDAO.getById(Integer.parseInt(req.getParameter("existingUserId")));
            } catch (NumberFormatException e) {
                // để customer = null
            }
            if (customer == null || !"CUSTOMER".equals(customer.getRole()) || !"ACTIVE".equals(customer.getStatus())) {
                fail(session, resp, back, "Chưa chọn được tài khoản khách. Hãy bấm \"Tìm\" và xác nhận đúng khách.");
                return;
            }
            userId = customer.getUserId();

        } else if ("NEW".equals(mode)) {
            String fullName = trim(req.getParameter("newFullName"));
            String phone = trim(req.getParameter("newPhone"));
            String email = trim(req.getParameter("newEmail"));
            String username = trim(req.getParameter("newUsername"));
            String password = trim(req.getParameter("newPassword"));

            String error = null;
            if (fullName.isEmpty()) error = "Vui lòng nhập họ tên khách.";
            else if (!phone.matches("\\d{9,11}")) error = "Số điện thoại phải gồm 9-11 chữ số.";
            else if (userDAO.isPhoneTaken(phone)) error = "SĐT này đã có tài khoản. Hãy chọn \"Khách đã có tài khoản\" để tìm.";

            if (error == null) {
                if (username.isEmpty()) username = phone;               // mặc định tên đăng nhập = SĐT
                if (email.isEmpty()) email = phone + "@khachhang.cinema.vn"; // khách chưa cung cấp email
                if (password.isEmpty()) password = randomPassword();    // mật khẩu tạm 6 số
                if (password.length() < 6) error = "Mật khẩu phải có ít nhất 6 ký tự.";
                else if (userDAO.isUsernameTaken(username)) error = "Tên đăng nhập đã tồn tại.";
                else if (userDAO.isEmailTaken(email)) error = "Email đã được sử dụng.";
            }
            if (error != null) {
                fail(session, resp, back, error);
                return;
            }

            User u = new User();
            u.setUsername(username);
            u.setPassword(PasswordUtil.hash(password));
            u.setFullName(fullName);
            u.setEmail(email);
            u.setPhone(phone);
            int newId = userDAO.registerReturnId(u);
            if (newId <= 0) {
                fail(session, resp, back, "Không tạo được tài khoản, vui lòng thử lại.");
                return;
            }
            userId = newId;
            newAccount = new HashMap<>();
            newAccount.put("username", username);
            newAccount.put("password", password);
            newAccount.put("fullName", fullName);

        } else {
            // WALKIN: không tài khoản, tên/SĐT là tùy chọn
            guestName = trim(req.getParameter("walkinName"));
            guestPhone = trim(req.getParameter("walkinPhone"));
            if (guestName.length() > 100) guestName = guestName.substring(0, 100);
            if (guestPhone.length() > 15) {
                fail(session, resp, back, "Số điện thoại quá dài.");
                return;
            }
        }

        // ----- 4. Tạo đơn + thanh toán (giá ghế do server tính theo loại ghế) -----
        Map<Integer, Integer> items = CartUtil.parseItems(req);
        int result = bookingDAO.createCounterBooking(userId, guestName, guestPhone,
                staff.getUserId(), payment, showtimeId, seatIds, items);

        if (result > 0) {
            if (newAccount != null) {
                newAccount.put("bookingId", result);
                session.setAttribute("newAccount", newAccount);   // hiện 1 lần trên màn hình in vé
            }
            resp.sendRedirect(req.getContextPath() + "/staff/ticket?bookingId=" + result);
            return;
        }

        String msg;
        switch (result) {
            case BookingDAO.SEAT_TAKEN: msg = "Có ghế vừa được bán. Vui lòng chọn lại."; break;
            case BookingDAO.OUT_OF_STOCK: msg = "Có sản phẩm đã hết hàng hoặc ngừng bán. Vui lòng chọn lại."; break;
            case BookingDAO.NOT_SELLABLE: msg = "Suất chiếu này đã quá giờ bán vé (quá 10 phút sau giờ chiếu)."; break;
            case BookingDAO.INVALID: msg = "Dữ liệu không hợp lệ (ghế không thuộc phòng chiếu hoặc số lượng sai)."; break;
            default: msg = "Bán vé thất bại, vui lòng thử lại.";
        }
        if (newAccount != null) {
            msg += " (Tài khoản " + newAccount.get("username") + " đã được tạo, hãy chọn \"Khách đã có tài khoản\".)";
        }
        fail(session, resp, back, msg);
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }

    private static String randomPassword() {
        SecureRandom rnd = new SecureRandom();
        return String.format("%06d", rnd.nextInt(1000000));
    }

    private void fail(HttpSession session, HttpServletResponse resp, String back, String msg) throws IOException {
        session.setAttribute("staffError", msg);
        resp.sendRedirect(back);
    }
}
