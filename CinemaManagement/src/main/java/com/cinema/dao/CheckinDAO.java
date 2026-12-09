package com.cinema.dao;

import com.cinema.util.DBConnection;

import java.sql.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Soát vé tại cửa phòng chiếu: mỗi ghế của mỗi đơn chỉ được vào 1 lần. */
public class CheckinDAO {

    /** Cho vào cửa sớm tối đa bao nhiêu phút trước giờ chiếu. */
    private static final int EARLY_MINUTES = 45;

    private static final Pattern CODE = Pattern.compile("^CDA(\\d{1,9})-([A-Za-z]+)(\\d{1,3})$");
    /** Khách/nhân viên đôi khi dán mã đơn (CDA000123) thay vì mã vé từng ghế (CDA000123-A5). */
    private static final Pattern ORDER_ONLY = Pattern.compile("^CDA(\\d{1,9})$");

    public static class Result {
        public final boolean ok;
        public final String message;
        public final String detail;
        public Result(boolean ok, String message, String detail) {
            this.ok = ok; this.message = message; this.detail = detail;
        }
        // Getter bắt buộc: JSP dùng ${result.ok}, ${result.message}, ${result.detail}
        public boolean isOk() { return ok; }
        public String getMessage() { return message; }
        public String getDetail() { return detail; }
    }

    public Result checkin(String rawCode, int staffId) {
        String code = rawCode == null ? "" : rawCode.trim().toUpperCase();
        Matcher mo = ORDER_ONLY.matcher(code);
        if (mo.matches()) return seatHint(Integer.parseInt(mo.group(1)));
        Matcher m = CODE.matcher(code);
        if (!m.matches()) return new Result(false, "Mã vé không đúng định dạng", "Mã vé có dạng CDA000123-A5");

        int bookingId = Integer.parseInt(m.group(1));
        String seatRow = m.group(2);
        int seatNumber = Integer.parseInt(m.group(3));

        String infoSql =
            "SELECT b.status, m.title, r.room_name, s.show_date, s.start_time, " +
            "  CASE WHEN GETDATE() < DATEADD(MINUTE, -" + EARLY_MINUTES + ", (CAST(s.show_date AS DATETIME) + CAST(s.start_time AS DATETIME))) THEN -1 " +
            "       WHEN GETDATE() > (CAST(s.show_date AS DATETIME) + CAST(s.end_time AS DATETIME)) THEN 1 ELSE 0 END AS win " +
            "FROM bookings b JOIN showtimes s ON b.showtime_id=s.showtime_id " +
            "JOIN movies m ON s.movie_id=m.movie_id JOIN rooms r ON s.room_id=r.room_id " +
            "WHERE b.booking_id=?";
        String seatSql =
            "SELECT bs.seat_id FROM booking_seats bs JOIN seats se ON bs.seat_id=se.seat_id " +
            "WHERE bs.booking_id=? AND se.seat_row=? AND se.seat_number=?";

        try (Connection conn = DBConnection.getConnection()) {
            String detail;
            try (PreparedStatement ps = conn.prepareStatement(infoSql)) {
                ps.setInt(1, bookingId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return new Result(false, "Không tìm thấy vé", "Mã đơn không tồn tại");
                    detail = rs.getString("title") + " | " + rs.getString("room_name") + " | " +
                             rs.getDate("show_date") + " " + rs.getTime("start_time").toString().substring(0, 5) +
                             " | Ghế " + seatRow + seatNumber;
                    if (!"PAID".equals(rs.getString("status")))
                        return new Result(false, "Vé đã bị hủy hoặc chưa thanh toán", detail);
                    int win = rs.getInt("win");
                    if (win < 0) return new Result(false, "Chưa đến giờ vào cửa", detail);
                    if (win > 0) return new Result(false, "Suất chiếu đã kết thúc", detail);
                }
            }

            int seatId;
            try (PreparedStatement ps = conn.prepareStatement(seatSql)) {
                ps.setInt(1, bookingId);
                ps.setString(2, seatRow);
                ps.setInt(3, seatNumber);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return new Result(false, "Ghế " + seatRow + seatNumber + " không thuộc đơn này", detail);
                    seatId = rs.getInt(1);
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO ticket_checkins (booking_id, seat_id, staff_id) VALUES (?,?,?)")) {
                ps.setInt(1, bookingId);
                ps.setInt(2, seatId);
                ps.setInt(3, staffId);
                ps.executeUpdate();
                return new Result(true, "VÉ HỢP LỆ - Mời khách vào phòng chiếu", detail);
            } catch (SQLException dup) {
                // vi phạm UNIQUE: ghế này đã được soát
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT checked_at FROM ticket_checkins WHERE booking_id=? AND seat_id=?")) {
                    ps.setInt(1, bookingId);
                    ps.setInt(2, seatId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            String t = rs.getTimestamp(1).toString();
                            return new Result(false, "VÉ ĐÃ ĐƯỢC SỬ DỤNG lúc " + t.substring(11, 16), detail);
                        }
                    }
                }
                throw dup;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return new Result(false, "Lỗi hệ thống, thử lại", "");
        }
    }

    /** Nhập mã đơn: không soát, chỉ gợi ý mã vé của từng ghế trong đơn. */
    private Result seatHint(int bookingId) {
        String sql = "SELECT se.seat_row, se.seat_number FROM booking_seats bs " +
                     "JOIN seats se ON bs.seat_id=se.seat_id WHERE bs.booking_id=? " +
                     "ORDER BY se.seat_row, se.seat_number";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                StringBuilder sb = new StringBuilder();
                String base = String.format("CDA%06d", bookingId);
                while (rs.next()) {
                    if (sb.length() > 0) sb.append(", ");
                    sb.append(base).append('-').append(rs.getString(1)).append(rs.getInt(2));
                }
                if (sb.length() == 0) return new Result(false, "Không tìm thấy vé", "Mã đơn không tồn tại");
                return new Result(false, "Đây là mã đơn, hãy nhập mã vé của từng ghế", "Mã vé các ghế: " + sb);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return new Result(false, "Lỗi hệ thống, thử lại", "");
        }
    }
}
