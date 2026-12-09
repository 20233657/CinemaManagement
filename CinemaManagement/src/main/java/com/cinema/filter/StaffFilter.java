package com.cinema.filter;

import com.cinema.model.User;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Chặn truy cập /staff/* (quầy bán vé) nếu chưa đăng nhập hoặc không phải STAFF/ADMIN.
 */
@WebFilter(urlPatterns = {"/staff/*"})
public class StaffFilter implements Filter {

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
        if (!user.isStaff() && !user.isAdmin()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Chỉ nhân viên mới được dùng quầy bán vé.");
            return;
        }
        chain.doFilter(request, response);
    }
}
