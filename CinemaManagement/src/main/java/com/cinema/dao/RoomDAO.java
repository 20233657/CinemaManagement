package com.cinema.dao;

import com.cinema.model.Room;
import com.cinema.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoomDAO {

    public List<Room> getAll() {
        List<Room> list = new ArrayList<>();
        String sql = "SELECT r.*, c.cinema_name FROM rooms r JOIN cinemas c ON r.cinema_id=c.cinema_id ORDER BY r.room_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public Room getById(int id) {
        String sql = "SELECT r.*, c.cinema_name FROM rooms r JOIN cinemas c ON r.cinema_id=c.cinema_id WHERE r.room_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    private Room mapRow(ResultSet rs) throws SQLException {
        Room r = new Room();
        r.setRoomId(rs.getInt("room_id"));
        r.setCinemaId(rs.getInt("cinema_id"));
        r.setCinemaName(rs.getString("cinema_name"));
        r.setRoomName(rs.getString("room_name"));
        r.setRoomType(rs.getString("room_type"));
        r.setTotalSeats(rs.getInt("total_seats"));
        return r;
    }
}
