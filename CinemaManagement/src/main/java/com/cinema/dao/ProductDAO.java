package com.cinema.dao;

import com.cinema.model.Product;
import com.cinema.util.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ProductDAO {

    private static final String[] CATEGORY_ORDER = {"COMBO", "POPCORN", "DRINK", "MERCH"};

    /** Sản phẩm đang bán, nhóm theo loại theo thứ tự cố định (dùng khi chọn ghế). */
    public Map<String, List<Product>> getActiveGrouped() {
        Map<String, List<Product>> map = new LinkedHashMap<>();
        for (String c : CATEGORY_ORDER) map.put(c, new ArrayList<>());
        String sql = "SELECT * FROM combos WHERE active=1 ORDER BY price";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Product p = mapRow(rs);
                map.computeIfAbsent(p.getCategory(), k -> new ArrayList<>()).add(p);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        map.values().removeIf(List::isEmpty);
        return map;
    }

    /** Sản phẩm nổi bật cho trang chủ: quà lưu niệm trước, rồi combo. */
    public List<Product> getHighlights() {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT TOP 6 * FROM combos WHERE active=1 AND category IN ('MERCH','COMBO') " +
                     "AND (stock IS NULL OR stock > 0) " +
                     "ORDER BY CASE category WHEN 'MERCH' THEN 0 ELSE 1 END, combo_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Product> getAll() {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM combos ORDER BY category, combo_name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean insert(Product p) {
        String sql = "INSERT INTO combos (combo_name, description, price, image_url, category, stock, active) VALUES (?,?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setString(2, p.getDescription());
            ps.setBigDecimal(3, p.getPrice());
            ps.setString(4, p.getImageUrl());
            ps.setString(5, p.getCategory());
            if (p.getStock() == null) ps.setNull(6, Types.INTEGER); else ps.setInt(6, p.getStock());
            ps.setBoolean(7, p.isActive());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean update(Product p) {
        String sql = "UPDATE combos SET combo_name=?, description=?, price=?, category=?, stock=?, active=? WHERE combo_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setString(2, p.getDescription());
            ps.setBigDecimal(3, p.getPrice());
            ps.setString(4, p.getCategory());
            if (p.getStock() == null) ps.setNull(5, Types.INTEGER); else ps.setInt(5, p.getStock());
            ps.setBoolean(6, p.isActive());
            ps.setInt(7, p.getProductId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    private Product mapRow(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setProductId(rs.getInt("combo_id"));
        p.setName(rs.getString("combo_name"));
        p.setDescription(rs.getString("description"));
        BigDecimal price = rs.getBigDecimal("price");
        p.setPrice(price);
        p.setImageUrl(rs.getString("image_url"));
        p.setCategory(rs.getString("category"));
        int stock = rs.getInt("stock");
        p.setStock(rs.wasNull() ? null : stock);
        p.setActive(rs.getBoolean("active"));
        return p;
    }
}
