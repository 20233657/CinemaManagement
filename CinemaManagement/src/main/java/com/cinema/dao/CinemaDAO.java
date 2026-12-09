package com.cinema.dao;

import com.cinema.model.Cinema;
import com.cinema.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CinemaDAO {

    public List<Cinema> getAll() {
        List<Cinema> list = new ArrayList<>();
        String sql = "SELECT * FROM cinemas ORDER BY cinema_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cinema c = new Cinema();
                c.setCinemaId(rs.getInt("cinema_id"));
                c.setCinemaName(rs.getString("cinema_name"));
                c.setAddress(rs.getString("address"));
                c.setHotline(rs.getString("hotline"));
                list.add(c);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}
