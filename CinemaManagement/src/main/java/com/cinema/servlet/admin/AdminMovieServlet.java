package com.cinema.servlet.admin;

import com.cinema.dao.MovieDAO;
import com.cinema.dao.ShowtimeDAO;
import com.cinema.model.Movie;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/** CRUD quản lý phim cho admin, phân biệt bằng tham số action */
@WebServlet(name = "AdminMovieServlet", urlPatterns = {"/admin/movies"})
public class AdminMovieServlet extends HttpServlet {

    private final MovieDAO movieDAO = new MovieDAO();
    private final ShowtimeDAO showtimeDAO = new ShowtimeDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "list";

        switch (action) {
            case "new":
                req.getRequestDispatcher("/views/admin/movie_form.jsp").forward(req, resp);
                break;
            case "edit":
                int editId = Integer.parseInt(req.getParameter("id"));
                req.setAttribute("movie", movieDAO.getById(editId));
                req.getRequestDispatcher("/views/admin/movie_form.jsp").forward(req, resp);
                break;
            case "delete":
                int delId = Integer.parseInt(req.getParameter("id"));
                movieDAO.delete(delId);
                resp.sendRedirect(req.getContextPath() + "/admin/movies");
                break;
            default:
                List<com.cinema.model.Movie> all = movieDAO.getAll();
                String f = req.getParameter("status");
                if (f != null && !f.isEmpty()) {
                    final String ff = f;
                    all = all.stream().filter(x -> ff.equals(x.getStatus())).collect(Collectors.toList());
                }
                req.setAttribute("movies", all);
                req.setAttribute("fStatus", f == null ? "" : f);
                req.setAttribute("upcoming", showtimeDAO.countUpcomingByMovie());
                req.getRequestDispatcher("/views/admin/movie_list.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        if ("schedule".equals(req.getParameter("action"))) { schedule(req, resp); return; }
        Movie m = new Movie();
        String idParam = req.getParameter("movieId");
        if (idParam != null && !idParam.isEmpty()) {
            m.setMovieId(Integer.parseInt(idParam));
        }
        m.setTitle(req.getParameter("title"));
        m.setDescription(req.getParameter("description"));
        m.setDuration(Integer.parseInt(req.getParameter("duration")));
        m.setGenre(req.getParameter("genre"));
        m.setDirector(req.getParameter("director"));
        m.setActors(req.getParameter("actors"));
        m.setPosterUrl(req.getParameter("posterUrl"));
        m.setTrailerUrl(req.getParameter("trailerUrl"));
        String releaseDateStr = req.getParameter("releaseDate");
        if (releaseDateStr != null && !releaseDateStr.isEmpty()) {
            m.setReleaseDate(LocalDate.parse(releaseDateStr));
        }
        m.setAgeRating(req.getParameter("ageRating"));
        m.setStatus(req.getParameter("status"));
        m.setFeatured(req.getParameter("featured") != null);

        if (idParam != null && !idParam.isEmpty()) {
            movieDAO.update(m);
        } else {
            movieDAO.insert(m);
        }
        // Phim chuyển sang "Đang chiếu" -> tự xếp suất chiếu 7 ngày tới nếu chưa có
        if ("SHOWING".equals(m.getStatus())) com.cinema.util.ShowtimeAutoScheduler.ensureNow();
        resp.sendRedirect(req.getContextPath() + "/admin/movies");
    }

    /** Đặt nhanh ngày khởi chiếu và trạng thái (Đang chiếu / Sắp chiếu / Ngừng chiếu) ngay trong danh sách. */
    private void schedule(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        jakarta.servlet.http.HttpSession ss = req.getSession();
        try {
            int id = Integer.parseInt(req.getParameter("movieId"));
            String status = req.getParameter("status");
            String d = req.getParameter("releaseDate");
            LocalDate date = (d == null || d.isBlank()) ? null : LocalDate.parse(d);
            if (!"SHOWING".equals(status) && !"COMING_SOON".equals(status) && !"ENDED".equals(status)) {
                throw new IllegalArgumentException("trạng thái");
            }
            if ("COMING_SOON".equals(status) && (date == null || !date.isAfter(LocalDate.now()))) {
                ss.setAttribute("flashType", "error");
                ss.setAttribute("flashMsg", "Phim sắp chiếu phải có ngày khởi chiếu sau hôm nay. Nếu phim chiếu từ hôm nay, hãy chọn \"Đang chiếu\".");
            } else {
                movieDAO.updateSchedule(id, date, status);
                String extra = "";
                if ("SHOWING".equals(status)) {
                    int n = com.cinema.util.ShowtimeAutoScheduler.ensureNow();
                    if (n > 0) extra = " Đã tự động tạo " + n + " suất chiếu cho 7 ngày tới.";
                }
                ss.setAttribute("flashType", "success");
                ss.setAttribute("flashMsg", "Đã cập nhật lịch lên phim." + extra);
            }
        } catch (RuntimeException e) {
            ss.setAttribute("flashType", "error");
            ss.setAttribute("flashMsg", "Dữ liệu không hợp lệ.");
        }
        String back = req.getParameter("back");
        resp.sendRedirect(req.getContextPath() + "/admin/movies" + (back == null || back.isEmpty() ? "" : "?status=" + back));
    }
}
