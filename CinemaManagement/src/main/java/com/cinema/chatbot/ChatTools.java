package com.cinema.chatbot;

import com.cinema.dao.BookingDAO;
import com.cinema.dao.CinemaDAO;
import com.cinema.dao.MovieDAO;
import com.cinema.dao.ProductDAO;
import com.cinema.dao.ShowtimeDAO;
import com.cinema.model.Booking;
import com.cinema.model.Cinema;
import com.cinema.model.Movie;
import com.cinema.model.Product;
import com.cinema.model.Showtime;
import com.cinema.model.User;
import com.cinema.util.PricingUtil;
import com.google.gson.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/**
 * Các "công cụ" để AI truy xuất dữ liệu thật của website (chỉ ĐỌC).
 * AI không có quyền ghi/sửa/xóa, và không đọc được dữ liệu của người khác:
 * công cụ get_my_bookings chỉ trả đơn của chính tài khoản đang đăng nhập.
 */
class ChatTools {

    private final MovieDAO movieDAO = new MovieDAO();
    private final ShowtimeDAO showtimeDAO = new ShowtimeDAO();
    private final CinemaDAO cinemaDAO = new CinemaDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final BookingDAO bookingDAO = new BookingDAO();
    private final Gson gson = new Gson();

    private final String ctx;
    private final User user;
    /** Các nút liên kết gợi ý kèm câu trả lời (tối đa 3). */
    final List<String[]> links = new ArrayList<>();

    ChatTools(String ctx, User user) { this.ctx = ctx; this.user = user; }

    // ------------------------------------------------------------ khai báo công cụ cho AI
    JsonArray definitions() {
        JsonArray a = new JsonArray();
        a.add(tool("search_movies",
            "Tìm/liệt kê phim của rạp (tên, thể loại, thời lượng, độ tuổi, đạo diễn, diễn viên, ngày khởi chiếu, trạng thái, mô tả).",
            props("status", prop("string", "SHOWING (đang chiếu), COMING_SOON (sắp chiếu) hoặc ALL. Mặc định ALL.", "SHOWING", "COMING_SOON", "ALL"),
                  "keyword", prop("string", "Từ khóa trong tên phim hoặc thể loại (tùy chọn).")), new String[]{}));
        a.add(tool("get_showtimes",
            "Lấy các suất chiếu thật trong một ngày, nhóm theo phim (rạp, phòng, định dạng, giờ bắt đầu/kết thúc, giá vé cơ bản). Suất đã qua giờ trong hôm nay sẽ không được trả về.",
            props("movie_id", prop("integer", "Mã phim (lấy từ search_movies). Bỏ trống để lấy mọi phim."),
                  "movie_keyword", prop("string", "Tên phim nếu chưa biết mã (tùy chọn)."),
                  "genre", prop("string", "Lọc theo thể loại, ví dụ Hài, Kinh dị, Hành động (tùy chọn)."),
                  "date", prop("string", "Ngày dạng YYYY-MM-DD (năm theo mục BÂY GIỜ). Mặc định là hôm nay."),
                  "cinema_id", prop("integer", "Mã rạp (lấy từ get_cinemas), bỏ trống = tất cả rạp.")), new String[]{}));
        a.add(tool("get_ticket_prices",
            "Giá vé cơ bản theo loại phòng (2D/3D/IMAX/4DX) trong vài ngày tới và mức phụ thu ghế VIP, ghế đôi.",
            props(), new String[]{}));
        a.add(tool("get_products",
            "Danh sách bắp, nước, combo, quà lưu niệm đang bán kèm giá và tình trạng còn hàng.",
            props("category", prop("string", "COMBO, POPCORN, DRINK, MERCH hoặc bỏ trống để lấy tất cả.", "COMBO", "POPCORN", "DRINK", "MERCH")), new String[]{}));
        a.add(tool("get_cinemas", "Danh sách rạp: mã rạp, tên, địa chỉ, hotline.", props(), new String[]{}));
        if (user != null) {
            a.add(tool("get_my_bookings",
                "Các đơn đặt vé gần đây của CHÍNH khách đang đăng nhập (mã vé, phim, suất, trạng thái, tổng tiền, có hủy online được không).",
                props(), new String[]{}));
        }
        return a;
    }

    // ------------------------------------------------------------ thực thi công cụ
    String execute(String name, JsonObject in) {
        try {
            switch (name) {
                case "search_movies":     return searchMovies(in);
                case "get_showtimes":     return getShowtimes(in);
                case "get_ticket_prices": return getPrices();
                case "get_products":      return getProducts(in);
                case "get_cinemas":       return getCinemas();
                case "get_my_bookings":   return getMyBookings();
                default: return err("Công cụ không tồn tại: " + name);
            }
        } catch (RuntimeException e) {
            e.printStackTrace();
            return err("Lỗi khi truy vấn dữ liệu: " + e.getMessage());
        }
    }

    private String searchMovies(JsonObject in) {
        String status = str(in, "status"); if (status == null) status = "ALL";
        String kw = str(in, "keyword");
        String nk = kw == null ? null : ChatbotService.norm(kw).trim();
        List<Movie> all = movieDAO.getAll();
        JsonArray out = new JsonArray();
        List<Movie> picked = new ArrayList<>();
        for (Movie m : all) {
            if ("ENDED".equals(m.getStatus())) continue;
            if (!"ALL".equals(status) && !status.equals(m.getStatus())) continue;
            if (nk != null && !nk.isEmpty()) {
                String hay = ChatbotService.norm(m.getTitle() + " " + nz(m.getGenre()));
                boolean ok = hay.contains(" " + nk + " ");
                if (!ok) { // khớp theo từng từ
                    ok = true;
                    for (String tk : nk.split(" ")) if (tk.length() >= 2 && !hay.contains(tk)) { ok = false; break; }
                }
                if (!ok) continue;
            }
            picked.add(m);
        }
        for (Movie m : picked) {
            if (out.size() >= 15) break;
            JsonObject o = new JsonObject();
            o.addProperty("movie_id", m.getMovieId());
            o.addProperty("title", m.getTitle());
            o.addProperty("status", m.getStatus());
            o.addProperty("release_date", m.getReleaseDate() == null ? null : m.getReleaseDate().toString());
            o.addProperty("duration_min", m.getDuration());
            o.addProperty("age_rating", m.getAgeRating());
            o.addProperty("genre", m.getGenre());
            o.addProperty("director", m.getDirector());
            o.addProperty("actors", m.getActors());
            String d = m.getDescription();
            o.addProperty("description", d == null ? null : (d.length() > 250 ? d.substring(0, 250) + "…" : d));
            o.addProperty("hot", m.isFeatured());
            out.add(o);
        }
        if (picked.size() <= 2) for (Movie m : picked) addLink("Xem phim: " + m.getTitle(), ctx + "/movie?id=" + m.getMovieId());
        else addLink("Xem danh sách phim", ctx + "/movies" + ("ALL".equals(status) ? "" : "?status=" + status));
        JsonObject r = new JsonObject();
        r.addProperty("count", picked.size());
        r.add("movies", out);
        return gson.toJson(r);
    }

    private String getShowtimes(JsonObject in) {
        LocalDate date = LocalDate.now();
        String d = str(in, "date");
        if (d != null && !d.isBlank()) {
            date = parseDate(d);
            if (date == null) return err("Không hiểu ngày \"" + d + "\". Hãy dùng dạng YYYY-MM-DD, ví dụ " + LocalDate.now() + ".");
        }
        Integer cinemaId = intv(in, "cinema_id");
        if (cinemaId != null) {
            boolean exists = false;
            for (Cinema c : cinemaDAO.getAll()) if (c.getCinemaId() == cinemaId) { exists = true; break; }
            if (!exists) cinemaId = null;   // mã rạp không có thật: bỏ lọc rạp thay vì trả về rỗng
        }
        Integer movieId = intv(in, "movie_id");
        String mk = str(in, "movie_keyword");
        String genre = str(in, "genre");

        // Xác định các phim cần lọc (theo mã phim / tên phim / thể loại)
        Set<Integer> ids = null;
        String filterText = null;
        if (movieId != null) { ids = Collections.singleton(movieId); filterText = "movie_id=" + movieId; }
        else if ((mk != null && !mk.isBlank()) || (genre != null && !genre.isBlank())) {
            ids = new HashSet<>();
            List<Movie> all = movieDAO.getAll();
            if (mk != null && !mk.isBlank()) { filterText = "tên/thể loại \"" + mk + "\""; for (Movie m : all) if (matches(mk, m.getTitle() + " " + nz(m.getGenre()))) ids.add(m.getMovieId()); }
            if (genre != null && !genre.isBlank()) { filterText = "thể loại \"" + genre + "\""; for (Movie m : all) if (matches(genre, nz(m.getGenre()))) ids.add(m.getMovieId()); }
            if (ids.isEmpty()) {
                JsonObject r = new JsonObject();
                r.addProperty("date", date.toString());
                r.addProperty("show_count", 0);
                r.addProperty("note", "Không có phim nào khớp bộ lọc " + filterText + ". Đây KHÔNG có nghĩa là ngày này không có lịch chiếu: hãy gọi search_movies để xem danh sách phim rồi gọi lại get_showtimes với movie_id.");
                return gson.toJson(r);
            }
        }

        List<Showtime> list = showtimeDAO.getByDate(date, cinemaId);
        boolean today = date.equals(LocalDate.now());
        Map<Integer, JsonObject> byMovie = new LinkedHashMap<>();
        Set<String> allTitles = new LinkedHashSet<>();
        int total = 0, allShows = 0;
        for (Showtime s : list) {
            if (today && s.isPast()) continue;
            allShows++;
            allTitles.add(s.getMovieTitle());
            if (ids != null && !ids.contains(s.getMovieId())) continue;
            if (total >= 120) continue;
            JsonObject mo = byMovie.get(s.getMovieId());
            if (mo == null) {
                mo = new JsonObject();
                mo.addProperty("movie_id", s.getMovieId());
                mo.addProperty("title", s.getMovieTitle());
                mo.addProperty("genre", s.getGenre());
                mo.addProperty("age_rating", s.getAgeRating());
                mo.add("shows", new JsonArray());
                byMovie.put(s.getMovieId(), mo);
            }
            JsonObject so = new JsonObject();
            so.addProperty("cinema", s.getCinemaName());
            so.addProperty("room", s.getRoomName());
            so.addProperty("format", s.getRoomType());
            so.addProperty("start", s.getStartText());
            so.addProperty("end", s.getEndText());
            so.addProperty("base_price_vnd", s.getBasePrice());
            mo.getAsJsonArray("shows").add(so);
            total++;
        }
        JsonArray movies = new JsonArray();
        for (JsonObject o : byMovie.values()) movies.add(o);
        if (byMovie.size() == 1) {
            JsonObject only = byMovie.values().iterator().next();
            addLink("Chọn suất & đặt vé", ctx + "/movie?id=" + only.get("movie_id").getAsInt() + "#showtimes");
        }
        addLink("Mở trang Lịch chiếu", ctx + "/schedule?date=" + date);
        JsonObject r = new JsonObject();
        r.addProperty("date", date.toString());
        r.addProperty("show_count", total);
        r.addProperty("total_shows_that_day_all_movies", allShows);   // tổng suất của MỌI phim trong ngày (không tính bộ lọc)
        r.add("movies", movies);
        if (total == 0) {
            if (allShows == 0) {
                LocalDate now = LocalDate.now();
                String why;
                if (date.isBefore(now)) why = "Ngày " + date + " đã qua.";
                else if (today) why = "Hôm nay không còn suất nào.";
                else if (date.isAfter(now.plusDays(6))) why = "Ngày " + date + " chưa mở lịch chiếu: lịch thường chỉ mở 7 ngày kể từ hôm nay (đến " + now.plusDays(6) + "). Hãy đề nghị khách xem lại sau hoặc chọn ngày trong khoảng đó.";
                else why = "Ngày " + date + " chưa có suất chiếu nào trong hệ thống.";
                r.addProperty("note", why);
            } else {
                r.addProperty("note", "Ngày " + date + " CÓ " + allShows + " suất của các phim: " + String.join("; ", allTitles) +
                    ". Chỉ là không có suất nào khớp bộ lọc" + (filterText == null ? "" : " " + filterText) + ". Đừng nói là ngày này không có lịch chiếu.");
            }
        }
        return gson.toJson(r);
    }

    /**
     * Hiểu ngày khách nhập theo nhiều cách: 2026-12-07, 07/12/2026, 7/12, "hôm nay", "ngày mai", "ngày kia",
     * "thứ 2", "thứ hai", "chủ nhật", "thứ bảy tuần sau", "cuối tuần", "mùng 7", "ngày 7", "ngày 7 tháng 12".
     * Trả về null nếu không hiểu.
     */
    static LocalDate parseDate(String raw) {
        return parseDate(raw, LocalDate.now());
    }

    static LocalDate parseDate(String raw, LocalDate today) {
        if (raw == null) return null;
        String s = raw.trim();
        try { return LocalDate.parse(s); } catch (RuntimeException ignored) { }
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("^(\\d{1,2})[/\\-.](\\d{1,2})(?:[/\\-.](\\d{2,4}))?$").matcher(s);
        if (m.matches()) {
            try {
                int day = Integer.parseInt(m.group(1)), mon = Integer.parseInt(m.group(2));
                int year = m.group(3) == null ? today.getYear() : Integer.parseInt(m.group(3));
                if (year < 100) year += 2000;
                return LocalDate.of(year, mon, day);
            } catch (RuntimeException ignored) { }
        }

        String n = ChatbotService.norm(s).trim();           // không dấu, chữ thường
        if (n.isEmpty()) return null;
        if (n.matches(".*\\b(hom nay|nay|bay gio|toi nay|chieu nay|sang nay)\\b.*") && !n.contains("mai")) return today;
        if (n.contains("ngay kia") || n.equals("kia")) return today.plusDays(2);
        if (n.contains("ngay mai") || n.equals("mai") || n.contains("toi mai") || n.contains("sang mai") || n.contains("chieu mai")) return today.plusDays(1);
        if (n.contains("hom qua")) return today.minusDays(1);

        boolean nextWeek = n.contains("tuan sau") || n.contains("tuan toi") || n.contains("tuan den");
        if (n.contains("cuoi tuan")) {
            LocalDate sat = today.with(java.time.temporal.TemporalAdjusters.nextOrSame(java.time.DayOfWeek.SATURDAY));
            return today.getDayOfWeek() == java.time.DayOfWeek.SUNDAY ? today : sat;
        }
        java.time.DayOfWeek dow = null;
        if (n.contains("chu nhat") || n.matches(".*\\bcn\\b.*")) dow = java.time.DayOfWeek.SUNDAY;
        else if (n.matches(".*\\bthu hai\\b.*")) dow = java.time.DayOfWeek.MONDAY;
        else if (n.matches(".*\\bthu ba\\b.*")) dow = java.time.DayOfWeek.TUESDAY;
        else if (n.matches(".*\\bthu tu\\b.*")) dow = java.time.DayOfWeek.WEDNESDAY;
        else if (n.matches(".*\\bthu nam\\b.*")) dow = java.time.DayOfWeek.THURSDAY;
        else if (n.matches(".*\\bthu sau\\b.*")) dow = java.time.DayOfWeek.FRIDAY;
        else if (n.matches(".*\\bthu bay\\b.*")) dow = java.time.DayOfWeek.SATURDAY;
        else {
            java.util.regex.Matcher t = java.util.regex.Pattern.compile("\\b(?:thu|t)\\s*([2-7])\\b").matcher(n);
            if (t.find()) dow = java.time.DayOfWeek.of(Integer.parseInt(t.group(1)) - 1);
        }
        if (dow != null) {
            if (nextWeek) return today.with(java.time.temporal.TemporalAdjusters.next(java.time.DayOfWeek.MONDAY)).with(java.time.temporal.TemporalAdjusters.nextOrSame(dow));
            return today.with(java.time.temporal.TemporalAdjusters.nextOrSame(dow));
        }

        // "mùng 7", "ngày 7", "ngày 7 tháng 12", "7 tháng 12"
        java.util.regex.Matcher dm = java.util.regex.Pattern.compile("(?:\\bmung|\\bngay|^)\\s*(\\d{1,2})(?:\\s*thang\\s*(\\d{1,2}))?(?:\\s*(?:nam)?\\s*(\\d{4}))?\\s*$").matcher(n);
        if (dm.find()) {
            try {
                int day = Integer.parseInt(dm.group(1));
                if (dm.group(2) != null) {
                    int mon = Integer.parseInt(dm.group(2));
                    int year = dm.group(3) != null ? Integer.parseInt(dm.group(3)) : today.getYear();
                    LocalDate c = LocalDate.of(year, mon, day);
                    if (dm.group(3) == null && c.isBefore(today)) c = c.plusYears(1);
                    return c;
                }
                LocalDate c = LocalDate.of(today.getYear(), today.getMonth(), Math.min(day, today.lengthOfMonth()));
                if (day <= today.lengthOfMonth() && c.isBefore(today)) c = c.plusMonths(1).withDayOfMonth(Math.min(day, c.plusMonths(1).lengthOfMonth()));
                return c;
            } catch (RuntimeException ignored) { }
        }
        return null;
    }

    /** Khớp không dấu: cả cụm hoặc mọi từ (từ >= 2 ký tự) đều xuất hiện nguyên từ trong văn bản. */
    private static boolean matches(String keyword, String text) {
        String hay = ChatbotService.norm(text);
        String nk = ChatbotService.norm(keyword).trim();
        if (nk.isEmpty()) return false;
        if (hay.contains(" " + nk + " ")) return true;
        for (String tk : nk.split(" ")) if (tk.length() >= 2 && !hay.contains(" " + tk + " ")) return false;
        return true;
    }

    private String getPrices() {
        Map<String, BigDecimal> base = new TreeMap<>();
        for (int d = 0; d < 3; d++)
            for (Showtime s : showtimeDAO.getByDate(LocalDate.now().plusDays(d), null))
                base.merge(s.getRoomType(), s.getBasePrice(), BigDecimal::min);
        JsonObject r = new JsonObject();
        JsonObject f = new JsonObject();
        for (Map.Entry<String, BigDecimal> e : base.entrySet()) f.addProperty(e.getKey(), e.getValue());
        r.add("base_price_by_room_type_vnd", f);
        r.addProperty("vip_surcharge_vnd", PricingUtil.VIP_SURCHARGE);
        r.addProperty("couple_seat_rule", "Ghế đôi (2 người) = 2 × giá cơ bản + " + PricingUtil.COUPLE_SURCHARGE.toPlainString() + " VND");
        r.addProperty("note", "Giá chính xác theo từng suất hiển thị ở bước chọn ghế.");
        return gson.toJson(r);
    }

    private String getProducts(JsonObject in) {
        String cat = str(in, "category");
        JsonArray out = new JsonArray();
        for (Map.Entry<String, List<Product>> e : productDAO.getActiveGrouped().entrySet()) {
            if (cat != null && !cat.equals(e.getKey())) continue;
            for (Product p : e.getValue()) {
                JsonObject o = new JsonObject();
                o.addProperty("name", p.getName());
                o.addProperty("category", p.getCategory());
                o.addProperty("price_vnd", p.getPrice());
                o.addProperty("description", p.getDescription());
                o.addProperty("in_stock", p.getStock() == null || p.getStock() > 0);
                out.add(o);
            }
        }
        JsonObject r = new JsonObject();
        r.add("products", out);
        return gson.toJson(r);
    }

    private String getCinemas() {
        JsonArray out = new JsonArray();
        for (Cinema c : cinemaDAO.getAll()) {
            JsonObject o = new JsonObject();
            o.addProperty("cinema_id", c.getCinemaId());
            o.addProperty("name", c.getCinemaName());
            o.addProperty("address", c.getAddress());
            o.addProperty("hotline", c.getHotline());
            out.add(o);
        }
        JsonObject r = new JsonObject();
        r.add("cinemas", out);
        r.addProperty("opening_hours", "08:00 - 23:30 mỗi ngày");
        return gson.toJson(r);
    }

    private String getMyBookings() {
        if (user == null) return err("Khách chưa đăng nhập.");
        JsonArray out = new JsonArray();
        int n = 0;
        for (Booking b : bookingDAO.getByUser(user.getUserId())) {
            if (++n > 10) break;
            JsonObject o = new JsonObject();
            o.addProperty("ticket_code", b.getTicketCode());
            o.addProperty("movie", b.getMovieTitle());
            o.addProperty("show_date", b.getShowDate());
            o.addProperty("start_time", b.getStartTimeText());
            o.addProperty("room", b.getRoomName());
            o.addProperty("status", b.getStatus());
            o.addProperty("channel", b.getChannel());
            o.addProperty("total_vnd", b.getTotalAmount());
            o.addProperty("can_cancel_online_now", b.isCancellable());
            out.add(o);
        }
        addLink("Mở Vé của tôi", ctx + "/account/tickets");
        JsonObject r = new JsonObject();
        r.add("bookings", out);
        return gson.toJson(r);
    }

    // ------------------------------------------------------------ tiện ích dựng JSON schema
    private void addLink(String label, String url) {
        if (links.size() >= 3) return;
        for (String[] l : links) if (l[1].equals(url)) return;
        links.add(new String[]{label, url});
    }

    private static String err(String m) { JsonObject o = new JsonObject(); o.addProperty("error", m); return o.toString(); }
    private static String nz(String s) { return s == null ? "" : s; }
    private static String str(JsonObject o, String k) {
        if (o == null || !o.has(k) || o.get(k).isJsonNull()) return null;
        String v = o.get(k).getAsString().trim();
        return v.isEmpty() || v.equalsIgnoreCase("null") || v.equalsIgnoreCase("all") ? null : v;
    }
    private static Integer intv(JsonObject o, String k) {
        // AI hay điền 0 / -1 cho tham số "không lọc": coi mọi giá trị không dương là "không có" (nếu không sẽ lọc nhầm ra 0 kết quả)
        try {
            if (o == null || !o.has(k) || o.get(k).isJsonNull()) return null;
            int v = o.get(k).getAsInt();
            return v > 0 ? Integer.valueOf(v) : null;
        } catch (RuntimeException e) { return null; }
    }

    private static JsonObject prop(String type, String desc, String... enums) {
        JsonObject p = new JsonObject();
        p.addProperty("type", type);
        p.addProperty("description", desc);
        if (enums.length > 0) { JsonArray e = new JsonArray(); for (String s : enums) e.add(s); p.add("enum", e); }
        return p;
    }
    private static JsonObject props(Object... kv) {
        JsonObject o = new JsonObject();
        for (int i = 0; i + 1 < kv.length; i += 2) o.add((String) kv[i], (JsonObject) kv[i + 1]);
        return o;
    }
    private static JsonObject tool(String name, String desc, JsonObject properties, String[] required) {
        JsonObject t = new JsonObject();
        t.addProperty("name", name);
        t.addProperty("description", desc);
        JsonObject s = new JsonObject();
        s.addProperty("type", "object");
        s.add("properties", properties);
        JsonArray r = new JsonArray(); for (String x : required) r.add(x);
        s.add("required", r);
        t.add("input_schema", s);
        return t;
    }
}
