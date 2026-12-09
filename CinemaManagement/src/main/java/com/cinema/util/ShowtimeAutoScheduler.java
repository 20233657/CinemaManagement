package com.cinema.util;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

/**
 * Tự động xếp suất chiếu cho các phim đang chiếu (trạng thái SHOWING).
 *
 * Vì sao cần: phim chuyển sang "Đang chiếu" nhưng chưa có suất chiếu nào từ hôm nay trở đi
 * thì khách không chọn được suất (trang phim báo "Hiện chưa có suất chiếu nào").
 *
 * Quy tắc xếp lịch (giống file sql/add_showtimes.sql):
 *  - Xếp cho DAYS ngày tới (tính từ hôm nay).
 *  - Mỗi phim tối thiểu 3 suất/ngày (phim hot: 4 suất). Chỉ BỔ SUNG phần còn thiếu, không xóa suất cũ.
 *  - Khung giờ: 09:00, 12:00, 15:00, 18:00, 21:00.
 *  - Phim C16/C18 không chiếu suất 09:00; phim P không chiếu suất 21:00.
 *  - Không suất nào kết thúc sau 23:30; các suất cùng phòng cách nhau tối thiểu 15 phút dọn phòng.
 *  - Không tạo suất đã qua giờ.
 *  - Giá: 2D 75.000 | 3D 85.000 | IMAX 95.000 | 4DX 110.000.
 */
public final class ShowtimeAutoScheduler {

    public static final int DAYS = 7;
    private static final LocalTime[] SLOTS = {
            LocalTime.of(9, 0), LocalTime.of(12, 0), LocalTime.of(15, 0),
            LocalTime.of(18, 0), LocalTime.of(21, 0)
    };
    private static final LocalTime LAST_END = LocalTime.of(23, 30);
    private static final int CLEAN_MINUTES = 15;
    private static final long THROTTLE_MS = 10 * 60 * 1000L;

    private static long lastRun = 0;

    private ShowtimeAutoScheduler() {}

    /** Gọi từ các trang khách: chỉ thực sự chạy tối đa 10 phút một lần. */
    public static synchronized void ensureThrottled() {
        long now = System.currentTimeMillis();
        if (now - lastRun < THROTTLE_MS) return;
        ensureNow();
    }

    /** Chạy ngay (dùng khi quản trị đổi trạng thái phim / khi ứng dụng khởi động). Trả về số suất đã tạo. */
    public static synchronized int ensureNow() {
        lastRun = System.currentTimeMillis();
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int n = fill(conn);
                conn.commit();
                return n;
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException | RuntimeException e) {
            e.printStackTrace();
            return 0;
        }
    }

    // ------------------------------------------------------------------
    private static class Movie {
        int id, duration, target;
        String age;
        int idx;
    }
    private static class Room { int id; String type; }
    private static class Slot {
        final LocalTime start, end;
        Slot(LocalTime s, LocalTime e) { start = s; end = e; }
    }

    private static int fill(Connection conn) throws SQLException {
        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();

        List<Movie> movies = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                 "SELECT movie_id, duration, age_rating, is_featured FROM movies WHERE status='SHOWING' ORDER BY movie_id")) {
            while (rs.next()) {
                Movie m = new Movie();
                m.id = rs.getInt(1); m.duration = rs.getInt(2); m.age = rs.getString(3);
                m.target = rs.getBoolean(4) ? 4 : 3;
                m.idx = movies.size();
                movies.add(m);
            }
        }
        List<Room> rooms = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT room_id, room_type FROM rooms ORDER BY room_id")) {
            while (rs.next()) { Room r = new Room(); r.id = rs.getInt(1); r.type = rs.getString(2); rooms.add(r); }
        }
        if (movies.isEmpty() || rooms.isEmpty()) return 0;

        // Suất hiện có trong khoảng ngày: roomBusy[ngày][phòng] = danh sách [bắt đầu, kết thúc]; movieStarts[ngày][phim] = các giờ bắt đầu
        Map<LocalDate, Map<Integer, List<Slot>>> roomBusy = new HashMap<>();
        Map<LocalDate, Map<Integer, Set<LocalTime>>> movieStarts = new HashMap<>();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT movie_id, room_id, show_date, start_time, end_time FROM showtimes WHERE show_date >= ? AND show_date < ?")) {
            ps.setDate(1, java.sql.Date.valueOf(today));
            ps.setDate(2, java.sql.Date.valueOf(today.plusDays(DAYS)));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LocalDate d = rs.getDate(3).toLocalDate();
                    LocalTime s = rs.getTime(4).toLocalTime(), e = rs.getTime(5).toLocalTime();
                    roomBusy.computeIfAbsent(d, k -> new HashMap<>()).computeIfAbsent(rs.getInt(2), k -> new ArrayList<>()).add(new Slot(s, e));
                    movieStarts.computeIfAbsent(d, k -> new HashMap<>()).computeIfAbsent(rs.getInt(1), k -> new HashSet<>()).add(s);
                }
            }
        }

        int inserted = 0;
        try (PreparedStatement ins = conn.prepareStatement(
                "INSERT INTO showtimes (movie_id, room_id, show_date, start_time, end_time, base_price) VALUES (?,?,?,?,?,?)")) {
            for (int day = 0; day < DAYS; day++) {
                LocalDate date = today.plusDays(day);
                Map<Integer, List<Slot>> busyByRoom = roomBusy.computeIfAbsent(date, k -> new HashMap<>());
                Map<Integer, Set<LocalTime>> startsByMovie = movieStarts.computeIfAbsent(date, k -> new HashMap<>());

                for (int round = 0; round < 4; round++) {
                    for (int k = 0; k < movies.size(); k++) {
                        Movie m = movies.get((k + day) % movies.size());   // xoay thứ tự phim theo ngày cho công bằng
                        Set<LocalTime> mine = startsByMovie.computeIfAbsent(m.id, x -> new HashSet<>());
                        if (mine.size() >= m.target) continue;

                        boolean placed = false;
                        for (int i = 0; i < SLOTS.length && !placed; i++) {
                            LocalTime start = SLOTS[(m.idx + round * 2 + i) % SLOTS.length];
                            LocalTime end = start.plusMinutes(m.duration);
                            if (!end.isAfter(start) || end.isAfter(LAST_END)) continue;
                            if (mine.contains(start)) continue;
                            if (start.equals(SLOTS[0]) && ("C16".equals(m.age) || "C18".equals(m.age))) continue;
                            if (start.equals(SLOTS[SLOTS.length - 1]) && "P".equals(m.age)) continue;
                            if (LocalDateTime.of(date, start).isBefore(now)) continue;

                            for (int j = 0; j < rooms.size(); j++) {
                                Room r = rooms.get((m.idx + i + j) % rooms.size());
                                if (isFree(busyByRoom.get(r.id), start, end)) {
                                    ins.setInt(1, m.id);
                                    ins.setInt(2, r.id);
                                    ins.setDate(3, java.sql.Date.valueOf(date));
                                    ins.setTime(4, Time.valueOf(start));
                                    ins.setTime(5, Time.valueOf(end));
                                    ins.setBigDecimal(6, java.math.BigDecimal.valueOf(priceFor(r.type)));
                                    ins.addBatch();
                                    busyByRoom.computeIfAbsent(r.id, x -> new ArrayList<>()).add(new Slot(start, end));
                                    mine.add(start);
                                    inserted++;
                                    placed = true;
                                    break;
                                }
                            }
                        }
                    }
                }
            }
            if (inserted > 0) ins.executeBatch();
        }
        return inserted;
    }

    /** Phòng trống nếu không suất nào chồng giờ (tính cả 15 phút dọn phòng hai đầu). */
    private static boolean isFree(List<Slot> busy, LocalTime start, LocalTime end) {
        if (busy == null) return true;
        LocalTime endPlus = end.plusMinutes(CLEAN_MINUTES);
        LocalTime startMinus = start.minusMinutes(CLEAN_MINUTES);
        for (Slot s : busy) {
            if (s.start.isBefore(endPlus) && s.end.isAfter(startMinus)) return false;
        }
        return true;
    }

    private static long priceFor(String roomType) {
        if (roomType == null) return 75000;
        switch (roomType) {
            case "IMAX": return 95000;
            case "3D":   return 85000;
            case "4DX":  return 110000;
            default:     return 75000;
        }
    }
}
