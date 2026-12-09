package com.cinema.dao;

import com.cinema.model.Showtime;
import com.cinema.util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

public class ShowtimeDAO {

    private static final String BASE_SELECT =
        "SELECT s.*, m.title AS movie_title, m.poster_url, m.duration, m.genre, m.age_rating, " +
        "       (SELECT COUNT(*) FROM bookings b WHERE b.showtime_id = s.showtime_id AND b.status <> 'CANCELLED') AS booking_count, " +
        "       r.room_name, r.room_type, c.cinema_id, c.cinema_name " +
        "FROM showtimes s " +
        "JOIN movies m ON s.movie_id = m.movie_id " +
        "JOIN rooms r ON s.room_id = r.room_id " +
        "JOIN cinemas c ON r.cinema_id = c.cinema_id ";

    public List<Showtime> getByMovie(int movieId) {
        List<Showtime> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE s.movie_id=? AND s.show_date >= CAST(GETDATE() AS DATE) ORDER BY s.show_date, s.start_time";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, movieId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }


    /** Lịch chiếu của một ngày (trang Lịch chiếu). cinemaId = null: tất cả rạp. */
    public List<Showtime> getByDate(LocalDate date, Integer cinemaId) {
        List<Showtime> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE s.show_date=? " + (cinemaId != null ? "AND c.cinema_id=? " : "") +
                     "ORDER BY m.title, r.room_type, c.cinema_id, s.start_time";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            if (cinemaId != null) ps.setInt(2, cinemaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /** Các suất của một phim từ hôm nay trở đi (cho chatbot trả lời giờ chiếu). */
    public List<Showtime> getUpcomingByMovieOnDate(int movieId, LocalDate date) {
        List<Showtime> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE s.movie_id=? AND s.show_date=? ORDER BY s.start_time";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, movieId);
            ps.setDate(2, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /** Suất chiếu còn bán được ở quầy: đến 10 phút sau giờ bắt đầu. */
    public List<Showtime> getSellable() {
        List<Showtime> list = new ArrayList<>();
        String sql = BASE_SELECT +
            "WHERE (CAST(s.show_date AS DATETIME) + CAST(s.start_time AS DATETIME)) > DATEADD(MINUTE, -10, GETDATE()) " +
            "ORDER BY s.show_date, m.title, s.start_time";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public Showtime getById(int id) {
        String sql = BASE_SELECT + "WHERE s.showtime_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public List<Showtime> getAll() {
        List<Showtime> list = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY s.show_date DESC, s.start_time";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean insert(Showtime s) {
        String sql = "INSERT INTO showtimes (movie_id, room_id, show_date, start_time, end_time, base_price) VALUES (?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, s.getMovieId());
            ps.setInt(2, s.getRoomId());
            ps.setDate(3, Date.valueOf(s.getShowDate()));
            ps.setTime(4, Time.valueOf(s.getStartTime()));
            ps.setTime(5, Time.valueOf(s.getEndTime()));
            ps.setBigDecimal(6, s.getBasePrice());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM showtimes WHERE showtime_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }


    /** Lọc suất chiếu cho trang admin. movieId/from/to có thể null; upcomingOnly=true chỉ lấy từ hôm nay. */
    public List<Showtime> search(Integer movieId, LocalDate from, LocalDate to, boolean upcomingOnly) {
        List<Showtime> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE 1=1 ");
        List<Object> args = new ArrayList<>();
        if (movieId != null) { sql.append("AND s.movie_id=? "); args.add(movieId); }
        if (from != null) { sql.append("AND s.show_date>=? "); args.add(Date.valueOf(from)); }
        else if (upcomingOnly) { sql.append("AND s.show_date>=CAST(GETDATE() AS DATE) "); }
        if (to != null) { sql.append("AND s.show_date<=? "); args.add(Date.valueOf(to)); }
        sql.append("ORDER BY s.show_date, s.start_time, m.title");
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < args.size(); i++) ps.setObject(i + 1, args.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /** Phòng đã có suất khác trùng giờ (cách nhau tối thiểu 15 phút để dọn phòng) chưa? */
    public boolean hasConflict(int roomId, LocalDate date, LocalTime start, LocalTime end) {
        LocalTime endPlus = end.plusMinutes(15);
        if (endPlus.isBefore(end)) endPlus = LocalTime.of(23, 59, 59);
        LocalTime startMinus = start.minusMinutes(15);
        if (startMinus.isAfter(start)) startMinus = LocalTime.MIN;
        String sql = "SELECT COUNT(*) FROM showtimes WHERE room_id=? AND show_date=? AND start_time < ? AND end_time > ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            ps.setDate(2, Date.valueOf(date));
            ps.setTime(3, Time.valueOf(endPlus));
            ps.setTime(4, Time.valueOf(startMinus));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return true;
    }

    /** Số suất chiếu sắp tới (từ hôm nay) của từng phim. */
    public Map<Integer, Integer> countUpcomingByMovie() {
        Map<Integer, Integer> map = new HashMap<>();
        String sql = "SELECT movie_id, COUNT(*) c FROM showtimes WHERE show_date >= CAST(GETDATE() AS DATE) GROUP BY movie_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) map.put(rs.getInt(1), rs.getInt(2));
        } catch (SQLException e) { e.printStackTrace(); }
        return map;
    }

    /** Chỉ xóa khi suất chưa có đơn đặt vé nào (tránh xóa dây chuyền các đơn). */
    public boolean deleteIfNoBookings(int id) {
        String sql = "DELETE FROM showtimes WHERE showtime_id=? " +
                     "AND NOT EXISTS (SELECT 1 FROM bookings WHERE showtime_id=?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    /** Dọn các suất đã chiếu xong (trước hôm nay) và chưa có đơn nào. Trả về số suất đã xóa. */
    public int deletePastWithoutBookings() {
        String sql = "DELETE FROM showtimes WHERE show_date < CAST(GETDATE() AS DATE) " +
                     "AND NOT EXISTS (SELECT 1 FROM bookings b WHERE b.showtime_id = showtimes.showtime_id)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            return ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private Showtime mapRow(ResultSet rs) throws SQLException {
        Showtime s = new Showtime();
        s.setShowtimeId(rs.getInt("showtime_id"));
        s.setMovieId(rs.getInt("movie_id"));
        s.setMovieTitle(rs.getString("movie_title"));
        s.setPosterUrl(rs.getString("poster_url"));
        s.setDuration(rs.getInt("duration"));
        s.setRoomId(rs.getInt("room_id"));
        s.setRoomName(rs.getString("room_name"));
        s.setRoomType(rs.getString("room_type"));
        s.setShowDate(rs.getDate("show_date").toLocalDate());
        s.setStartTime(rs.getTime("start_time").toLocalTime());
        s.setEndTime(rs.getTime("end_time").toLocalTime());
        s.setBasePrice(rs.getBigDecimal("base_price"));
        s.setBookingCount(rs.getInt("booking_count"));
        s.setCinemaId(rs.getInt("cinema_id"));
        s.setCinemaName(rs.getString("cinema_name"));
        s.setGenre(rs.getString("genre"));
        s.setAgeRating(rs.getString("age_rating"));
        return s;
    }
}
