package com.cinema.servlet.admin;

import com.cinema.dao.MovieDAO;
import com.cinema.dao.RoomDAO;
import com.cinema.dao.ShowtimeDAO;
import com.cinema.model.Movie;
import com.cinema.model.Showtime;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/** Quản lý lịch chiếu: xem/lọc, thêm suất lẻ, lập lịch hàng loạt, xóa, dọn suất cũ. */
@WebServlet(name = "AdminShowtimeServlet", urlPatterns = {"/admin/showtimes"})
public class AdminShowtimeServlet extends HttpServlet {

    private static final int MAX_DAYS = 62;

    private final ShowtimeDAO showtimeDAO = new ShowtimeDAO();
    private final MovieDAO movieDAO = new MovieDAO();
    private final RoomDAO roomDAO = new RoomDAO();

    private void flash(HttpServletRequest req, String type, String msg) {
        HttpSession ss = req.getSession();
        ss.setAttribute("flashType", type);
        ss.setAttribute("flashMsg", msg);
    }

    /** Phim có thể xếp lịch: đang chiếu + sắp chiếu. */
    private List<Movie> schedulableMovies() {
        List<Movie> list = new ArrayList<>(movieDAO.getByStatus("SHOWING"));
        list.addAll(movieDAO.getByStatus("COMING_SOON"));
        return list;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "list";

        switch (action) {
            case "new":
            case "bulk": {
                req.setAttribute("movies", schedulableMovies());
                req.setAttribute("rooms", roomDAO.getAll());
                req.setAttribute("today", LocalDate.now());
                String page = action.equals("new") ? "showtime_form.jsp" : "showtime_bulk.jsp";
                req.getRequestDispatcher("/views/admin/" + page).forward(req, resp);
                break;
            }
            case "delete": {
                try {
                    int id = Integer.parseInt(req.getParameter("id"));
                    if (showtimeDAO.deleteIfNoBookings(id)) flash(req, "success", "Đã xóa suất chiếu.");
                    else flash(req, "error", "Không xóa được: suất chiếu đã có đơn đặt vé (hãy hủy các đơn trước).");
                } catch (NumberFormatException e) { flash(req, "error", "Mã suất chiếu không hợp lệ."); }
                resp.sendRedirect(req.getContextPath() + "/admin/showtimes");
                break;
            }
            case "cleanup": {
                int n = showtimeDAO.deletePastWithoutBookings();
                flash(req, "success", "Đã dọn " + n + " suất chiếu cũ (đã chiếu xong, không có đơn).");
                resp.sendRedirect(req.getContextPath() + "/admin/showtimes");
                break;
            }
            default: {
                Integer movieId = parseInt(req.getParameter("movieId"));
                LocalDate from = parseDate(req.getParameter("from"));
                LocalDate to = parseDate(req.getParameter("to"));
                boolean showPast = "1".equals(req.getParameter("past"));
                List<Showtime> list = showtimeDAO.search(movieId, from, to, !showPast);
                req.setAttribute("showtimes", list);
                req.setAttribute("movies", movieDAO.getAll());
                req.setAttribute("fMovieId", movieId);
                req.setAttribute("fFrom", from);
                req.setAttribute("fTo", to);
                req.setAttribute("fPast", showPast);
                req.getRequestDispatcher("/views/admin/showtime_list.jsp").forward(req, resp);
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        try {
            if ("bulk".equals(action)) bulk(req);
            else single(req);
        } catch (RuntimeException e) {
            flash(req, "error", "Dữ liệu không hợp lệ: " + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/admin/showtimes");
    }

    /** Thêm một suất lẻ (giờ kết thúc tự tính từ thời lượng phim nếu để trống). */
    private void single(HttpServletRequest req) {
        int movieId = Integer.parseInt(req.getParameter("movieId"));
        int roomId = Integer.parseInt(req.getParameter("roomId"));
        LocalDate date = LocalDate.parse(req.getParameter("showDate"));
        LocalTime start = LocalTime.parse(req.getParameter("startTime"));
        Movie m = movieDAO.getById(movieId);
        if (m == null) { flash(req, "error", "Không tìm thấy phim."); return; }
        String endStr = req.getParameter("endTime");
        LocalTime end = (endStr == null || endStr.isBlank()) ? start.plusMinutes(m.getDuration()) : LocalTime.parse(endStr);
        if (!end.isAfter(start)) { flash(req, "error", "Giờ kết thúc phải sau giờ bắt đầu và trong cùng ngày."); return; }
        if (LocalDateTime.of(date, start).isBefore(LocalDateTime.now())) { flash(req, "error", "Không thể tạo suất chiếu trong quá khứ."); return; }
        if (showtimeDAO.hasConflict(roomId, date, start, end)) { flash(req, "error", "Phòng đã có suất chiếu trùng hoặc sát giờ (cần cách nhau 15 phút)."); return; }

        Showtime s = new Showtime();
        s.setMovieId(movieId); s.setRoomId(roomId); s.setShowDate(date);
        s.setStartTime(start); s.setEndTime(end);
        s.setBasePrice(new BigDecimal(req.getParameter("basePrice")));
        if (showtimeDAO.insert(s)) flash(req, "success", "Đã thêm suất chiếu " + date + " " + start + " - " + end + ".");
        else flash(req, "error", "Không lưu được suất chiếu.");
    }

    /** Lập lịch hàng loạt: phim x phòng x khoảng ngày x khung giờ x thứ trong tuần. */
    private void bulk(HttpServletRequest req) {
        int movieId = Integer.parseInt(req.getParameter("movieId"));
        Movie m = movieDAO.getById(movieId);
        if (m == null) { flash(req, "error", "Không tìm thấy phim."); return; }
        LocalDate from = LocalDate.parse(req.getParameter("dateFrom"));
        LocalDate to = LocalDate.parse(req.getParameter("dateTo"));
        if (to.isBefore(from)) { flash(req, "error", "Ngày kết thúc phải sau hoặc bằng ngày bắt đầu."); return; }
        if (from.plusDays(MAX_DAYS).isBefore(to)) { flash(req, "error", "Mỗi lần chỉ lập lịch tối đa " + MAX_DAYS + " ngày."); return; }

        String[] roomIdStr = req.getParameterValues("roomIds");
        if (roomIdStr == null || roomIdStr.length == 0) { flash(req, "error", "Hãy chọn ít nhất một phòng chiếu."); return; }

        TreeSet<LocalTime> times = new TreeSet<>();
        String[] chosen = req.getParameterValues("times");
        if (chosen != null) for (String t : chosen) times.add(LocalTime.parse(t));
        String custom = req.getParameter("customTimes");
        if (custom != null) for (String t : custom.split("[,;\\s]+")) {
            if (t.isBlank()) continue;
            times.add(LocalTime.parse(t.length() == 4 && t.charAt(1) == ':' ? "0" + t : t));
        }
        if (times.isEmpty()) { flash(req, "error", "Hãy chọn ít nhất một khung giờ chiếu."); return; }

        String[] dow = req.getParameterValues("dow");
        List<DayOfWeek> days = new ArrayList<>();
        if (dow != null) for (String d : dow) days.add(DayOfWeek.of(Integer.parseInt(d)));
        if (days.isEmpty()) { flash(req, "error", "Hãy chọn ít nhất một ngày trong tuần."); return; }

        BigDecimal price = new BigDecimal(req.getParameter("basePrice"));
        LocalDateTime now = LocalDateTime.now();
        int added = 0, conflict = 0, past = 0, overflow = 0;

        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            if (!days.contains(d.getDayOfWeek())) continue;
            for (String rid : roomIdStr) {
                int roomId = Integer.parseInt(rid);
                for (LocalTime start : times) {
                    LocalTime end = start.plusMinutes(m.getDuration());
                    if (!end.isAfter(start)) { overflow++; continue; }      // qua nửa đêm
                    if (LocalDateTime.of(d, start).isBefore(now)) { past++; continue; }
                    if (showtimeDAO.hasConflict(roomId, d, start, end)) { conflict++; continue; }
                    Showtime s = new Showtime();
                    s.setMovieId(movieId); s.setRoomId(roomId); s.setShowDate(d);
                    s.setStartTime(start); s.setEndTime(end); s.setBasePrice(price);
                    if (showtimeDAO.insert(s)) added++;
                }
            }
        }
        StringBuilder sb = new StringBuilder("Đã tạo " + added + " suất chiếu cho phim \"" + m.getTitle() + "\".");
        if (conflict > 0) sb.append(" Bỏ qua ").append(conflict).append(" suất trùng giờ phòng.");
        if (past > 0) sb.append(" Bỏ qua ").append(past).append(" suất đã qua giờ.");
        if (overflow > 0) sb.append(" Bỏ qua ").append(overflow).append(" suất kết thúc sau nửa đêm.");
        flash(req, added > 0 ? "success" : "error", sb.toString());
    }

    private static Integer parseInt(String s) {
        try { return (s == null || s.isBlank()) ? null : Integer.valueOf(s); } catch (NumberFormatException e) { return null; }
    }
    private static LocalDate parseDate(String s) {
        try { return (s == null || s.isBlank()) ? null : LocalDate.parse(s); } catch (RuntimeException e) { return null; }
    }
}
