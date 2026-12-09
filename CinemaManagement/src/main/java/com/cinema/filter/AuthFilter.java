package com.cinema.filter;

import com.cinema.model.User;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Chặn truy cập /booking/* và /account/* nếu chưa đăng nhập.
 */
@WebFilter(urlPatterns = {"/booking/*", "/account/*"})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;

        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        // Tài khoản do nhân viên tạo hộ phải đổi mật khẩu trước khi dùng tiếp
        String path = req.getRequestURI().substring(req.getContextPath().length());
        if (user.isMustChangePassword() && !path.startsWith("/account/password")) {
            resp.sendRedirect(req.getContextPath() + "/account/password");
            return;
        }
        chain.doFilter(request, response);
    }
}
