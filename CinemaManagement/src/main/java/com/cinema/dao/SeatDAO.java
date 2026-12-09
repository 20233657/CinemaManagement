package com.cinema.dao;

import com.cinema.model.Seat;
import com.cinema.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SeatDAO {

    /** Lấy toàn bộ ghế của 1 phòng, đánh dấu ghế nào đã được đặt (PAID/PENDING) cho 1 suất chiếu cụ thể. */
    public List<Seat> getSeatsForShowtime(int roomId, int showtimeId) {
        List<Seat> seats = new ArrayList<>();
        Set<Integer> bookedSeatIds = getBookedSeatIds(showtimeId);

        String sql = "SELECT * FROM seats WHERE room_id=? ORDER BY seat_row, seat_number";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Seat s = new Seat();
                    s.setSeatId(rs.getInt("seat_id"));
                    s.setRoomId(rs.getInt("room_id"));
                    s.setSeatRow(rs.getString("seat_row"));
                    s.setSeatNumber(rs.getInt("seat_number"));
                    s.setSeatType(rs.getString("seat_type"));
                    s.setBooked(bookedSeatIds.contains(s.getSeatId()));
                    seats.add(s);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return seats;
    }

    public Set<Integer> getBookedSeatIds(int showtimeId) {
        Set<Integer> ids = new HashSet<>();
        String sql = "SELECT bs.seat_id FROM booking_seats bs " +
                     "JOIN bookings b ON bs.booking_id=b.booking_id " +
                     "WHERE b.showtime_id=? AND b.status IN ('PENDING','PAID')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, showtimeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ids.add(rs.getInt("seat_id"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return ids;
    }

    public Seat getById(int seatId) {
        String sql = "SELECT * FROM seats WHERE seat_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, seatId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Seat s = new Seat();
                    s.setSeatId(rs.getInt("seat_id"));
                    s.setRoomId(rs.getInt("room_id"));
                    s.setSeatRow(rs.getString("seat_row"));
                    s.setSeatNumber(rs.getInt("seat_number"));
                    s.setSeatType(rs.getString("seat_type"));
                    return s;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }
}
