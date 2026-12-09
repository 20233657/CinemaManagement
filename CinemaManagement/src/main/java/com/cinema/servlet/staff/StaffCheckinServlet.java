package com.cinema.servlet.staff;

import com.cinema.dao.CheckinDAO;
import com.cinema.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

/** Soát vé: nhập hoặc quét mã QR (máy quét hoạt động như bàn phím) rồi Enter. */
@WebServlet(name = "StaffCheckinServlet", urlPatterns = {"/staff/checkin"})
public class StaffCheckinServlet extends HttpServlet {

    private final CheckinDAO checkinDAO = new CheckinDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/views/staff/checkin.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        User user = (User) req.getSession().getAttribute("user");
        String code = req.getParameter("code");
        req.setAttribute("code", code);
        req.setAttribute("result", checkinDAO.checkin(code, user.getUserId()));
        req.getRequestDispatcher("/views/staff/checkin.jsp").forward(req, resp);
    }
}
