package com.cinema.servlet;

import com.cinema.dao.UserDAO;
import com.cinema.model.User;
import com.cinema.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet(name = "LoginServlet", urlPatterns = {"/login"})
public class LoginServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/views/user/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");

        User user = userDAO.checkLogin(username, PasswordUtil.hash(password));
        if (user == null) {
            req.setAttribute("error", "Tên đăng nhập hoặc mật khẩu không đúng!");
            req.getRequestDispatcher("/views/user/login.jsp").forward(req, resp);
            return;
        }

        HttpSession session = req.getSession();
        session.setAttribute("user", user);

        if (user.isMustChangePassword()) {
            resp.sendRedirect(req.getContextPath() + "/account/password");   // lần đầu: bắt buộc đổi mật khẩu
        } else if (user.isAdmin()) {
            resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
        } else if (user.isStaff()) {
            resp.sendRedirect(req.getContextPath() + "/staff/counter");   // nhân viên vào thẳng quầy bán vé
        } else {
            resp.sendRedirect(req.getContextPath() + "/HomeController");
        }
    }
}
