package com.cinema.servlet.user;

import com.cinema.dao.CinemaDAO;
import com.cinema.dao.ShowtimeDAO;
import com.cinema.model.ScheduleMovie;
import com.cinema.model.Showtime;
import com.cinema.util.ShowtimeAutoScheduler;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;

/** Trang Lịch chiếu: chọn ngày (7 ngày tới), rạp, định dạng; hiển thị giờ chiếu theo từng phim. */
@WebServlet(name = "ScheduleServlet", urlPatterns = {"/schedule"})
public class ScheduleServlet extends HttpServlet {

    private static final int DAYS = 7;
    private static final String[] DOW = {"", "Thứ 2", "Thứ 3", "Thứ 4", "Thứ 5", "Thứ 6", "Thứ 7", "CN"};

    private final ShowtimeDAO showtimeDAO = new ShowtimeDAO();
    private final CinemaDAO cinemaDAO = new CinemaDAO();

    /** Một ô chọn ngày trên thanh tab. */
    public static class DayTab {
        private final String iso, dow, label;
        DayTab(LocalDate d) {
            this.iso = d.toString();
            DayOfWeek w = d.getDayOfWeek();
            this.dow = DOW[w.getValue()];
            this.label = String.format("%02d/%02d", d.getDayOfMonth(), d.getMonthValue());
        }
        public String getIso() { return iso; }
        public String getDow() { return dow; }
        public String getLabel() { return label; }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        ShowtimeAutoScheduler.ensureThrottled();

        LocalDate today = LocalDate.now();
        LocalDate date = today;
        try {
            String d = req.getParameter("date");
            if (d != null && !d.isBlank()) date = LocalDate.parse(d);
        } catch (RuntimeException ignored) { }
        if (date.isBefore(today) || date.isAfter(today.plusDays(DAYS - 1))) date = today;

        Integer cinemaId = null;
        try {
            String c = req.getParameter("cinema");
            if (c != null && !c.isBlank()) cinemaId = Integer.valueOf(c);
        } catch (NumberFormatException ignored) { }

        String format = req.getParameter("format");
        if (format != null && format.isBlank()) format = null;

        List<Showtime> all = showtimeDAO.getByDate(date, cinemaId);
        // Danh sách định dạng có trong ngày (để làm ô lọc)
        TreeSet<String> formatOptions = new TreeSet<>();
        for (Showtime s : all) formatOptions.add(s.getRoomType());

        Map<Integer, ScheduleMovie> byMovie = new LinkedHashMap<>();
        for (Showtime s : all) {
            if (format != null && !format.equals(s.getRoomType())) continue;
            ScheduleMovie m = byMovie.get(s.getMovieId());
            if (m == null) {
                m = new ScheduleMovie();
                m.setMovieId(s.getMovieId());
                m.setTitle(s.getMovieTitle());
                m.setPosterUrl(s.getPosterUrl());
                m.setGenre(s.getGenre());
                m.setAgeRating(s.getAgeRating());
                m.setDuration(s.getDuration());
                byMovie.put(s.getMovieId(), m);
            }
            String key = s.getRoomType() + (cinemaId == null ? " · " + s.getCinemaName() : "");
            m.getFormats().computeIfAbsent(key, k -> new ArrayList<>()).add(s);
        }

        List<DayTab> tabs = new ArrayList<>();
        for (int i = 0; i < DAYS; i++) tabs.add(new DayTab(today.plusDays(i)));

        req.setAttribute("tabs", tabs);
        req.setAttribute("selDate", date.toString());
        req.setAttribute("isToday", date.equals(today));
        req.setAttribute("dateText", DOW[date.getDayOfWeek().getValue()] + ", " +
                String.format("%02d/%02d/%d", date.getDayOfMonth(), date.getMonthValue(), date.getYear()));
        req.setAttribute("cinemas", cinemaDAO.getAll());
        req.setAttribute("selCinema", cinemaId);
        req.setAttribute("formatOptions", formatOptions);
        req.setAttribute("selFormat", format);
        req.setAttribute("scheduleMovies", new ArrayList<>(byMovie.values()));
        req.getRequestDispatcher("/views/user/schedule.jsp").forward(req, resp);
    }
}
