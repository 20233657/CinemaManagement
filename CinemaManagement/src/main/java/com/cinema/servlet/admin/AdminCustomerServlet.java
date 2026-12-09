package com.cinema.servlet.admin;

import com.cinema.dao.UserDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "AdminCustomerServlet", urlPatterns = {"/admin/customers"})
public class AdminCustomerServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if ("toggle".equals(action)) {
            int id = Integer.parseInt(req.getParameter("id"));
            String status = req.getParameter("status");
            userDAO.updateStatus(id, "ACTIVE".equals(status) ? "LOCKED" : "ACTIVE");
            resp.sendRedirect(req.getContextPath() + "/admin/customers");
            return;
        }
        req.setAttribute("customers", userDAO.getAllCustomers());
        req.getRequestDispatcher("/views/admin/customer_list.jsp").forward(req, resp);
    }
}
