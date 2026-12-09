package com.cinema.dao;

import com.cinema.model.Movie;
import com.cinema.util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MovieDAO {

    private static long lastPromote = 0;

    /** Phim SẮP CHIẾU đã tới ngày khởi chiếu thì tự chuyển sang ĐANG CHIẾU (kiểm tra tối đa mỗi 60 giây). */
    public static synchronized void promoteDue() {
        long now = System.currentTimeMillis();
        if (now - lastPromote < 60_000) return;
        lastPromote = now;
        String sql = "UPDATE movies SET status='SHOWING' WHERE status='COMING_SOON' " +
                     "AND release_date IS NOT NULL AND release_date <= CAST(GETDATE() AS DATE)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    /** Đặt ngày khởi chiếu và trạng thái cho phim (dùng cho thao tác nhanh trong danh sách). */
    public boolean updateSchedule(int id, LocalDate releaseDate, String status) {
        String sql = "UPDATE movies SET release_date=?, status=? WHERE movie_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (releaseDate == null) ps.setNull(1, Types.DATE); else ps.setDate(1, Date.valueOf(releaseDate));
            ps.setString(2, status);
            ps.setInt(3, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public List<Movie> getAll() {
        promoteDue();
        List<Movie> list = new ArrayList<>();
        String sql = "SELECT * FROM movies ORDER BY movie_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Movie> getByStatus(String status) {
        promoteDue();
        List<Movie> list = new ArrayList<>();
        String sql = "SELECT * FROM movies WHERE status=? ORDER BY release_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /** Phim hot cho banner trang khách: ưu tiên phim đang chiếu, rồi phim sắp chiếu. */
    public List<Movie> getFeatured() {
        promoteDue();
        List<Movie> list = new ArrayList<>();
        String sql = "SELECT TOP 6 * FROM movies WHERE is_featured=1 AND status IN ('SHOWING','COMING_SOON') " +
                     "ORDER BY CASE status WHEN 'SHOWING' THEN 0 ELSE 1 END, release_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /** Phim cho banner trang chủ: TẤT CẢ phim đang chiếu (tối đa 8), phim hot lên đầu. */
    public List<Movie> getHero() {
        promoteDue();
        List<Movie> list = new ArrayList<>();
        String sql = "SELECT TOP 8 * FROM movies WHERE status='SHOWING' " +
                     "ORDER BY is_featured DESC, release_date DESC, movie_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Movie> search(String keyword) {
        promoteDue();
        List<Movie> list = new ArrayList<>();
        String sql = "SELECT * FROM movies WHERE title LIKE ? ORDER BY movie_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public Movie getById(int id) {
        String sql = "SELECT * FROM movies WHERE movie_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean insert(Movie m) {
        String sql = "INSERT INTO movies (title,description,duration,genre,director,actors,poster_url,trailer_url,release_date,age_rating,status,is_featured) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindParams(ps, m);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean update(Movie m) {
        String sql = "UPDATE movies SET title=?,description=?,duration=?,genre=?,director=?,actors=?,poster_url=?,trailer_url=?,release_date=?,age_rating=?,status=?,is_featured=? WHERE movie_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindParams(ps, m);
            ps.setInt(13, m.getMovieId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM movies WHERE movie_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    private void bindParams(PreparedStatement ps, Movie m) throws SQLException {
        ps.setString(1, m.getTitle());
        ps.setString(2, m.getDescription());
        ps.setInt(3, m.getDuration());
        ps.setString(4, m.getGenre());
        ps.setString(5, m.getDirector());
        ps.setString(6, m.getActors());
        ps.setString(7, m.getPosterUrl());
        ps.setString(8, m.getTrailerUrl());
        ps.setDate(9, m.getReleaseDate() != null ? Date.valueOf(m.getReleaseDate()) : null);
        ps.setString(10, m.getAgeRating());
        ps.setString(11, m.getStatus());
        ps.setBoolean(12, m.isFeatured());
    }

    private Movie mapRow(ResultSet rs) throws SQLException {
        Movie m = new Movie();
        m.setMovieId(rs.getInt("movie_id"));
        m.setTitle(rs.getString("title"));
        m.setDescription(rs.getString("description"));
        m.setDuration(rs.getInt("duration"));
        m.setGenre(rs.getString("genre"));
        m.setDirector(rs.getString("director"));
        m.setActors(rs.getString("actors"));
        m.setPosterUrl(rs.getString("poster_url"));
        m.setBackdropUrl(rs.getString("backdrop_url"));
        m.setTrailerUrl(rs.getString("trailer_url"));
        Date d = rs.getDate("release_date");
        if (d != null) m.setReleaseDate(d.toLocalDate());
        m.setAgeRating(rs.getString("age_rating"));
        m.setStatus(rs.getString("status"));
        m.setFeatured(rs.getBoolean("is_featured"));
        return m;
    }
}
