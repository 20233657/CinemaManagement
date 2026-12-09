package com.cinema.servlet;

import com.cinema.dao.UserDAO;
import com.cinema.model.User;
import com.cinema.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet(name = "RegisterServlet", urlPatterns = {"/register"})
public class RegisterServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/views/user/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");
        String fullName = req.getParameter("fullName");
        String email = req.getParameter("email");
        String phone = req.getParameter("phone");

        String error = null;
        if (username == null || username.trim().isEmpty()) error = "Vui lòng nhập tên đăng nhập.";
        else if (password == null || password.length() < 6) error = "Mật khẩu phải có ít nhất 6 ký tự.";
        else if (!password.equals(confirmPassword)) error = "Mật khẩu xác nhận không khớp.";
        else if (userDAO.isUsernameTaken(username)) error = "Tên đăng nhập đã tồn tại.";
        else if (userDAO.isEmailTaken(email)) error = "Email đã được sử dụng.";

        if (error != null) {
            req.setAttribute("error", error);
            req.getRequestDispatcher("/views/user/register.jsp").forward(req, resp);
            return;
        }

        User u = new User();
        u.setUsername(username);
        u.setPassword(PasswordUtil.hash(password));
        u.setFullName(fullName);
        u.setEmail(email);
        u.setPhone(phone);

        boolean ok = userDAO.register(u);
        if (ok) {
            req.setAttribute("success", "Đăng ký thành công! Vui lòng đăng nhập.");
            req.getRequestDispatcher("/views/user/login.jsp").forward(req, resp);
        } else {
            req.setAttribute("error", "Đăng ký thất bại, vui lòng thử lại.");
            req.getRequestDispatcher("/views/user/register.jsp").forward(req, resp);
        }
    }
}
