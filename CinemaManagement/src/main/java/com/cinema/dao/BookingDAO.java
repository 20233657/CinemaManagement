package com.cinema.dao;

import com.cinema.model.Booking;
import com.cinema.model.BookingItem;
import com.cinema.model.Seat;
import com.cinema.util.DBConnection;
import com.cinema.util.PricingUtil;

import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

public class BookingDAO {

    // Mã kết quả âm khi tạo đơn không thành công
    public static final int SEAT_TAKEN = -1;     // ghế đã có người mua
    public static final int OUT_OF_STOCK = -2;   // sản phẩm hết hàng / ngừng bán
    public static final int NOT_SELLABLE = -3;   // suất chiếu đã quá giờ bán
    public static final int INVALID = -4;        // dữ liệu không hợp lệ (ghế không thuộc phòng, số lượng sai...)

    /** Thời điểm bắt đầu suất chiếu (SQL Server). Cần alias s cho bảng showtimes. */
    private static final String START_DT = "(CAST(s.show_date AS DATETIME) + CAST(s.start_time AS DATETIME))";

    /** Khách được hủy vé online trước giờ chiếu tối thiểu bao nhiêu phút. */
    private static final int CUSTOMER_CANCEL_MINUTES = 60;

    private static final String DETAIL_FIELDS =
        "b.*, COALESCE(u.full_name, b.customer_name, N'Khách vãng lai') AS cust_name, " +
        "COALESCE(u.phone, b.customer_phone) AS cust_phone, u.username AS cust_username, " +
        "st.full_name AS staff_name, m.title AS movie_title, s.show_date, s.start_time, " +
        "r.room_name, r.room_type, c.cinema_name, c.address AS cinema_address, c.hotline AS cinema_hotline ";

    private static final String DETAIL_FROM =
        "FROM bookings b " +
        "LEFT JOIN users u ON b.user_id = u.user_id " +
        "LEFT JOIN users st ON b.staff_id = st.user_id " +
        "JOIN showtimes s ON b.showtime_id = s.showtime_id " +
        "JOIN movies m ON s.movie_id = m.movie_id " +
        "JOIN rooms r ON s.room_id = r.room_id " +
        "JOIN cinemas c ON r.cinema_id = c.cinema_id ";

    /** Khách đặt vé online (có tài khoản): chỉ được đặt trước giờ chiếu. */
    public int createBooking(int userId, int showtimeId, List<Integer> seatIds, Map<Integer, Integer> items) {
        return create(userId, null, null, null, "ONLINE", "ONLINE", showtimeId, seatIds, items, 0);
    }

    /** Nhân viên bán tại quầy: bán được đến 10 phút sau giờ chiếu. userId = null nếu khách không có tài khoản. */
    public int createCounterBooking(Integer userId, String customerName, String customerPhone,
                                    int staffId, String paymentMethod, int showtimeId,
                                    List<Integer> seatIds, Map<Integer, Integer> items) {
        return create(userId, customerName, customerPhone, staffId, "COUNTER", paymentMethod,
                      showtimeId, seatIds, items, 10);
    }

    /**
     * Tạo đơn trong 1 TRANSACTION.
     * - Khóa dòng suất chiếu (UPDLOCK) để các lần bán cùng suất xếp hàng lần lượt => không thể bán trùng ghế.
     * - Giá ghế do server tính theo loại ghế, không tin giá từ trình duyệt.
     * - Sản phẩm trừ tồn kho, lưu giá tại thời điểm bán.
     */
    private int create(Integer userId, String customerName, String customerPhone, Integer staffId,
                       String channel, String paymentMethod, int showtimeId,
                       List<Integer> seatIdsIn, Map<Integer, Integer> items, int graceMinutes) {
        List<Integer> seatIds = new ArrayList<>(new LinkedHashSet<>(seatIdsIn)); // bỏ ghế trùng
        if (seatIds.isEmpty()) return INVALID;

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // 1) Khóa suất chiếu + kiểm tra còn bán được
            int roomId;
            BigDecimal basePrice;
            String lockSql =
                "SELECT s.room_id, s.base_price, " +
                "  CASE WHEN " + START_DT + " > DATEADD(MINUTE, ?, GETDATE()) THEN 1 ELSE 0 END AS sellable " +
                "FROM showtimes s WITH (UPDLOCK, ROWLOCK) WHERE s.showtime_id=?";
            try (PreparedStatement ps = conn.prepareStatement(lockSql)) {
                ps.setInt(1, -graceMinutes);
                ps.setInt(2, showtimeId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) { conn.rollback(); return INVALID; }
                    if (rs.getInt("sellable") == 0) { conn.rollback(); return NOT_SELLABLE; }
                    roomId = rs.getInt("room_id");
                    basePrice = rs.getBigDecimal("base_price");
                }
            }

            // 2) Kiểm tra ghế thuộc phòng, còn trống; tính giá theo loại ghế
            Map<Integer, BigDecimal> seatPrices = new LinkedHashMap<>();
            String seatTypeSql = "SELECT seat_type FROM seats WHERE seat_id=? AND room_id=?";
            String takenSql =
                "SELECT COUNT(*) FROM booking_seats bs JOIN bookings b ON bs.booking_id=b.booking_id " +
                "WHERE b.showtime_id=? AND b.status IN ('PENDING','PAID') AND bs.seat_id=?";
            try (PreparedStatement typePs = conn.prepareStatement(seatTypeSql);
                 PreparedStatement takenPs = conn.prepareStatement(takenSql)) {
                for (int seatId : seatIds) {
                    typePs.setInt(1, seatId);
                    typePs.setInt(2, roomId);
                    try (ResultSet rs = typePs.executeQuery()) {
                        if (!rs.next()) { conn.rollback(); return INVALID; }
                        seatPrices.put(seatId, PricingUtil.seatPrice(rs.getString(1), basePrice));
                    }
                    takenPs.setInt(1, showtimeId);
                    takenPs.setInt(2, seatId);
                    try (ResultSet rs = takenPs.executeQuery()) {
                        rs.next();
                        if (rs.getInt(1) > 0) { conn.rollback(); return SEAT_TAKEN; }
                    }
                }
            }

            // 3) Sản phẩm: kiểm tra đang bán, đủ hàng, trừ kho
            Map<Integer, BigDecimal> itemPrices = new LinkedHashMap<>();
            if (items != null) {
                String prodSql = "SELECT price, stock, active FROM combos WITH (UPDLOCK, ROWLOCK) WHERE combo_id=?";
                String stockSql = "UPDATE combos SET stock = stock - ? WHERE combo_id=? AND stock IS NOT NULL";
                for (Map.Entry<Integer, Integer> e : items.entrySet()) {
                    int qty = e.getValue();
                    if (qty <= 0) continue;
                    if (qty > 20) { conn.rollback(); return INVALID; }
                    boolean limited;
                    try (PreparedStatement ps = conn.prepareStatement(prodSql)) {
                        ps.setInt(1, e.getKey());
                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next() || !rs.getBoolean("active")) { conn.rollback(); return OUT_OF_STOCK; }
                            int stock = rs.getInt("stock");
                            limited = !rs.wasNull();
                            if (limited && stock < qty) { conn.rollback(); return OUT_OF_STOCK; }
                            itemPrices.put(e.getKey(), rs.getBigDecimal("price"));
                        }
                    }
                    if (limited) {
                        try (PreparedStatement ps = conn.prepareStatement(stockSql)) {
                            ps.setInt(1, qty);
                            ps.setInt(2, e.getKey());
                            ps.executeUpdate();
                        }
                    }
                }
            }

            // 4) Tổng tiền
            BigDecimal total = BigDecimal.ZERO;
            for (BigDecimal p : seatPrices.values()) total = total.add(p);
            for (Map.Entry<Integer, BigDecimal> e : itemPrices.entrySet()) {
                total = total.add(e.getValue().multiply(new BigDecimal(items.get(e.getKey()))));
            }

            // 5) Tạo đơn
            int bookingId;
            String insertBookingSql =
                "INSERT INTO bookings (user_id, showtime_id, total_amount, status, customer_name, customer_phone, staff_id, channel, payment_method) " +
                "VALUES (?,?,?,'PAID',?,?,?,?,?)";
            try (PreparedStatement ps = conn.prepareStatement(insertBookingSql, Statement.RETURN_GENERATED_KEYS)) {
                if (userId == null) ps.setNull(1, Types.INTEGER); else ps.setInt(1, userId);
                ps.setInt(2, showtimeId);
                ps.setBigDecimal(3, total);
                ps.setString(4, blankToNull(customerName));
                ps.setString(5, blankToNull(customerPhone));
                if (staffId == null) ps.setNull(6, Types.INTEGER); else ps.setInt(6, staffId);
                ps.setString(7, channel);
                ps.setString(8, paymentMethod);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    bookingId = keys.getInt(1);
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO booking_seats (booking_id, seat_id, price) VALUES (?,?,?)")) {
                for (Map.Entry<Integer, BigDecimal> e : seatPrices.entrySet()) {
                    ps.setInt(1, bookingId);
                    ps.setInt(2, e.getKey());
                    ps.setBigDecimal(3, e.getValue());
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            if (!itemPrices.isEmpty()) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO booking_combos (booking_id, combo_id, quantity, unit_price) VALUES (?,?,?,?)")) {
                    for (Map.Entry<Integer, BigDecimal> e : itemPrices.entrySet()) {
                        ps.setInt(1, bookingId);
                        ps.setInt(2, e.getKey());
                        ps.setInt(3, items.get(e.getKey()));
                        ps.setBigDecimal(4, e.getValue());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
            }

            conn.commit();
            return bookingId;

        } catch (SQLException e) {
            e.printStackTrace();
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            return 0;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
        }
    }

    private static String blankToNull(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }

    // ===================== HỦY ĐƠN (có hoàn lại tồn kho) =====================

    private interface Binder { void bind(PreparedStatement ps) throws SQLException; }

    /** Chạy câu UPDATE hủy đơn; nếu có đơn bị hủy thì hoàn lại tồn kho sản phẩm. Gom chung 1 transaction. */
    private boolean cancelTx(String updateSql, Binder binder, int bookingId) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);
            boolean ok;
            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                binder.bind(ps);
                ok = ps.executeUpdate() > 0;
            }
            if (ok) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE c SET c.stock = c.stock + bc.quantity FROM combos c " +
                        "JOIN booking_combos bc ON bc.combo_id = c.combo_id " +
                        "WHERE bc.booking_id=? AND c.stock IS NOT NULL")) {
                    ps.setInt(1, bookingId);
                    ps.executeUpdate();
                }
            }
            conn.commit();
            return ok;
        } catch (SQLException e) {
            e.printStackTrace();
            if (conn != null) { try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); } }
            return false;
        } finally {
            if (conn != null) { try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ex) { ex.printStackTrace(); } }
        }
    }

    /**
     * Khách tự hủy: chỉ đơn ONLINE, đang PAID, còn cách giờ chiếu tối thiểu 60 phút.
     * Vé mua tại quầy khách KHÔNG tự hủy được (đã thu tiền mặt, phải nhờ nhân viên).
     */
    public boolean cancelBooking(int bookingId, int userId) {
        String sql =
            "UPDATE b SET status='CANCELLED', cancelled_at=GETDATE(), cancel_reason=N'Khách tự hủy online', cancelled_by=b.user_id " +
            "FROM bookings b JOIN showtimes s ON b.showtime_id=s.showtime_id " +
            "WHERE b.booking_id=? AND b.user_id=? AND b.channel='ONLINE' AND b.status='PAID' " +
            "AND " + START_DT + " > DATEADD(MINUTE, " + CUSTOMER_CANCEL_MINUTES + ", GETDATE())";
        return cancelTx(sql, ps -> { ps.setInt(1, bookingId); ps.setInt(2, userId); }, bookingId);
    }

    /**
     * Nhân viên hủy đơn bán tại quầy, bắt buộc ghi lý do.
     * Nhân viên chỉ hủy được trước giờ chiếu; quản trị viên (override = true) hủy được mọi lúc.
     */
    public boolean cancelCounterBooking(int bookingId, int byUserId, String reason, boolean override) {
        String sql =
            "UPDATE b SET status='CANCELLED', cancelled_at=GETDATE(), cancel_reason=?, cancelled_by=? " +
            "FROM bookings b JOIN showtimes s ON b.showtime_id=s.showtime_id " +
            "WHERE b.booking_id=? AND b.channel='COUNTER' AND b.status='PAID' " +
            "AND (? = 1 OR " + START_DT + " > GETDATE())";
        return cancelTx(sql, ps -> {
            ps.setString(1, reason);
            ps.setInt(2, byUserId);
            ps.setInt(3, bookingId);
            ps.setInt(4, override ? 1 : 0);
        }, bookingId);
    }

    // ===================== TRUY VẤN =====================

    public List<Booking> getByUser(int userId) {
        List<Booking> list = new ArrayList<>();
        String sql =
            "SELECT b.*, m.title AS movie_title, s.show_date, s.start_time, r.room_name, " +
            "  CASE WHEN b.channel='ONLINE' AND b.status='PAID' AND " + START_DT + " > DATEADD(MINUTE, " + CUSTOMER_CANCEL_MINUTES + ", GETDATE()) " +
            "       THEN 1 ELSE 0 END AS can_cancel " +
            "FROM bookings b " +
            "JOIN showtimes s ON b.showtime_id = s.showtime_id " +
            "JOIN movies m ON s.movie_id = m.movie_id " +
            "JOIN rooms r ON s.room_id = r.room_id " +
            "WHERE b.user_id=? ORDER BY b.booking_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Booking b = mapBase(rs);
                    b.setCancellable(rs.getInt("can_cancel") == 1);
                    list.add(b);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Booking> getAll() {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT " + DETAIL_FIELDS + DETAIL_FROM + "ORDER BY b.booking_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapDetail(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /** Các đơn bán tại quầy gần đây (để nhân viên in lại vé / hủy vé). */
    public List<Booking> getCounterBookings(int limit) {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT TOP " + limit + " " + DETAIL_FIELDS + DETAIL_FROM +
                     "WHERE b.channel='COUNTER' ORDER BY b.booking_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapDetail(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public Booking getById(int bookingId) {
        String sql = "SELECT " + DETAIL_FIELDS + DETAIL_FROM + "WHERE b.booking_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Booking b = mapDetail(rs);
                    b.setSeats(getSeatsForBooking(bookingId));
                    b.setItems(getItemsForBooking(bookingId));
                    return b;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public List<Seat> getSeatsForBooking(int bookingId) {
        List<Seat> seats = new ArrayList<>();
        String sql = "SELECT se.*, bs.price AS seat_price FROM booking_seats bs " +
                     "JOIN seats se ON bs.seat_id=se.seat_id WHERE bs.booking_id=? ORDER BY se.seat_row, se.seat_number";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Seat s = new Seat();
                    s.setSeatId(rs.getInt("seat_id"));
                    s.setSeatRow(rs.getString("seat_row"));
                    s.setSeatNumber(rs.getInt("seat_number"));
                    s.setSeatType(rs.getString("seat_type"));
                    s.setPrice(rs.getBigDecimal("seat_price"));
                    seats.add(s);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return seats;
    }

    public List<BookingItem> getItemsForBooking(int bookingId) {
        List<BookingItem> items = new ArrayList<>();
        String sql = "SELECT c.combo_name, c.category, bc.quantity, bc.unit_price FROM booking_combos bc " +
                     "JOIN combos c ON bc.combo_id=c.combo_id WHERE bc.booking_id=? ORDER BY bc.booking_combo_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BookingItem i = new BookingItem();
                    i.setName(rs.getString("combo_name"));
                    i.setCategory(rs.getString("category"));
                    i.setQuantity(rs.getInt("quantity"));
                    i.setUnitPrice(rs.getBigDecimal("unit_price"));
                    items.add(i);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return items;
    }

    public BigDecimal getTotalRevenue() {
        String sql = "SELECT COALESCE(SUM(total_amount),0) FROM bookings WHERE status='PAID'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getBigDecimal(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return BigDecimal.ZERO;
    }

    public int getTotalTicketsSold() {
        String sql = "SELECT COUNT(*) FROM booking_seats bs JOIN bookings b ON bs.booking_id=b.booking_id WHERE b.status='PAID'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    /** Cột chung có trong mọi câu truy vấn đơn đặt vé. */
    private Booking mapBase(ResultSet rs) throws SQLException {
        Booking b = new Booking();
        b.setBookingId(rs.getInt("booking_id"));
        b.setUserId(rs.getInt("user_id"));          // NULL -> 0
        b.setShowtimeId(rs.getInt("showtime_id"));
        b.setMovieTitle(rs.getString("movie_title"));
        b.setShowDate(rs.getDate("show_date").toString());
        b.setStartTime(rs.getTime("start_time").toString());
        b.setRoomName(rs.getString("room_name"));
        Timestamp ts = rs.getTimestamp("booking_date");
        if (ts != null) b.setBookingDate(ts.toLocalDateTime());
        b.setTotalAmount(rs.getBigDecimal("total_amount"));
        b.setStatus(rs.getString("status"));
        b.setChannel(rs.getString("channel"));
        b.setPaymentMethod(rs.getString("payment_method"));
        b.setStaffId(rs.getInt("staff_id"));         // NULL -> 0
        b.setCancelReason(rs.getString("cancel_reason"));
        return b;
    }

    /** Dùng cho câu truy vấn có DETAIL_FIELDS. */
    private Booking mapDetail(ResultSet rs) throws SQLException {
        Booking b = mapBase(rs);
        b.setCustomerName(rs.getString("cust_name"));
        b.setCustomerPhone(rs.getString("cust_phone"));
        b.setCustomerUsername(rs.getString("cust_username"));
        b.setStaffName(rs.getString("staff_name"));
        b.setRoomType(rs.getString("room_type"));
        b.setCinemaName(rs.getString("cinema_name"));
        b.setCinemaAddress(rs.getString("cinema_address"));
        b.setCinemaHotline(rs.getString("cinema_hotline"));
        return b;
    }
}
