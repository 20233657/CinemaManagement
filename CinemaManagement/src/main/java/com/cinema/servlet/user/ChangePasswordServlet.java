package com.cinema.servlet.user;

import com.cinema.dao.UserDAO;
import com.cinema.model.User;
import com.cinema.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

/** Đổi mật khẩu. Tài khoản do nhân viên tạo hộ bị bắt buộc đổi ở lần đăng nhập đầu tiên. */
@WebServlet(name = "ChangePasswordServlet", urlPatterns = {"/account/password"})
public class ChangePasswordServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/views/user/change_password.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        User user = (User) req.getSession().getAttribute("user");
        String current = req.getParameter("currentPassword");
        String next = req.getParameter("newPassword");
        String confirm = req.getParameter("confirmPassword");

        String error = null;
        if (current == null || next == null || confirm == null) error = "Vui lòng nhập đầy đủ thông tin.";
        else if (userDAO.checkLogin(user.getUsername(), PasswordUtil.hash(current)) == null) error = "Mật khẩu hiện tại không đúng.";
        else if (next.length() < 8) error = "Mật khẩu mới phải có ít nhất 8 ký tự.";
        else if (!next.equals(confirm)) error = "Mật khẩu xác nhận không khớp.";
        else if (next.equals(current)) error = "Mật khẩu mới phải khác mật khẩu hiện tại.";

        if (error != null) {
            req.setAttribute("error", error);
            req.getRequestDispatcher("/views/user/change_password.jsp").forward(req, resp);
            return;
        }

        if (userDAO.changePassword(user.getUserId(), PasswordUtil.hash(next))) {
            user.setMustChangePassword(false);
            req.getSession().setAttribute("user", user);
            req.getSession().setAttribute("flashSuccess", "Đổi mật khẩu thành công.");
            String target = user.isAdmin() ? "/admin/dashboard" : user.isStaff() ? "/staff/counter" : "/HomeController";
            resp.sendRedirect(req.getContextPath() + target);
        } else {
            req.setAttribute("error", "Không đổi được mật khẩu, vui lòng thử lại.");
            req.getRequestDispatcher("/views/user/change_password.jsp").forward(req, resp);
        }
    }
}
