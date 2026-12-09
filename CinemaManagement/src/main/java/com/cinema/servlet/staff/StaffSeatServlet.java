package com.cinema.servlet.staff;

import com.cinema.dao.ProductDAO;
import com.cinema.dao.SeatDAO;
import com.cinema.dao.ShowtimeDAO;
import com.cinema.model.Seat;
import com.cinema.model.Showtime;
import com.cinema.util.PricingUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Chọn ghế + nhập thông tin khách tại quầy. */
@WebServlet(name = "StaffSeatServlet", urlPatterns = {"/staff/seats"})
public class StaffSeatServlet extends HttpServlet {

    private final ShowtimeDAO showtimeDAO = new ShowtimeDAO();
    private final SeatDAO seatDAO = new SeatDAO();
    private final ProductDAO productDAO = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        int showtimeId;
        try {
            showtimeId = Integer.parseInt(req.getParameter("showtimeId"));
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        Showtime showtime = showtimeDAO.getById(showtimeId);
        if (showtime == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        List<Seat> seats = seatDAO.getSeatsForShowtime(showtime.getRoomId(), showtimeId);
        Map<String, List<Seat>> seatMap = new LinkedHashMap<>();
        for (Seat s : seats) {
            s.setPrice(PricingUtil.seatPrice(s.getSeatType(), showtime.getBasePrice()));
            seatMap.computeIfAbsent(s.getSeatRow(), k -> new ArrayList<>()).add(s);
        }

        req.setAttribute("showtime", showtime);
        req.setAttribute("priceNormal", PricingUtil.seatPrice("NORMAL", showtime.getBasePrice()));
        req.setAttribute("priceVip", PricingUtil.seatPrice("VIP", showtime.getBasePrice()));
        req.setAttribute("priceCouple", PricingUtil.seatPrice("COUPLE", showtime.getBasePrice()));
        req.setAttribute("seatMap", seatMap);
        req.setAttribute("products", productDAO.getActiveGrouped());
        req.getRequestDispatcher("/views/staff/seats.jsp").forward(req, resp);
    }
}
