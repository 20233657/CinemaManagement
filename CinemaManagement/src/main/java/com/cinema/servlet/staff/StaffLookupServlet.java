package com.cinema.servlet.staff;

import com.cinema.dao.UserDAO;
import com.cinema.model.User;
import com.google.gson.Gson;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/** AJAX: tìm tài khoản khách hàng theo tên đăng nhập / SĐT / email. */
@WebServlet(name = "StaffLookupServlet", urlPatterns = {"/staff/lookup"})
public class StaffLookupServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String q = req.getParameter("q");
        User u = (q == null || q.trim().isEmpty()) ? null : userDAO.findCustomer(q.trim());

        Map<String, Object> out = new HashMap<>();
        if (u == null) {
            out.put("found", false);
        } else {
            out.put("found", true);
            out.put("userId", u.getUserId());
            out.put("fullName", u.getFullName());
            out.put("username", u.getUsername());
            out.put("phone", u.getPhone() == null ? "" : u.getPhone());
        }
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(new Gson().toJson(out));
    }
}
