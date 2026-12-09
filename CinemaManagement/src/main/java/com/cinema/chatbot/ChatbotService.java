package com.cinema.chatbot;

import com.cinema.dao.CinemaDAO;
import com.cinema.dao.MovieDAO;
import com.cinema.dao.ProductDAO;
import com.cinema.dao.ShowtimeDAO;
import com.cinema.model.Cinema;
import com.cinema.model.Movie;
import com.cinema.model.Product;
import com.cinema.model.Showtime;
import com.cinema.util.PricingUtil;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDate;
import java.util.*;

/**
 * Chatbot tự trả lời theo từ khóa (không cần dịch vụ AI bên ngoài).
 * Câu trả lời về phim, giờ chiếu, bắp nước, rạp lấy trực tiếp từ database;
 * phần chính sách (hủy vé, độ tuổi, thanh toán...) khớp với quy tắc đang chạy trong hệ thống.
 *
 * Muốn thêm câu hỏi mới: thêm một Intent vào danh sách INTENTS (từ khóa viết KHÔNG DẤU, chữ thường)
 * rồi thêm một nhánh case tương ứng trong answer().
 */
public class ChatbotService {

    private static final String HOTLINE = "1900 2606";
    private static final String HOURS = "08:00 - 23:30 mỗi ngày";

    private final MovieDAO movieDAO = new MovieDAO();
    private final ShowtimeDAO showtimeDAO = new ShowtimeDAO();
    private final CinemaDAO cinemaDAO = new CinemaDAO();
    private final ProductDAO productDAO = new ProductDAO();

    // ------------------------------------------------------------------ nhận diện ý định
    private static class Intent {
        final String name; final int weight; final String[] keys;
        Intent(String name, int weight, String... keys) { this.name = name; this.weight = weight; this.keys = keys; }
    }

    private static final List<Intent> INTENTS = Arrays.asList(
        new Intent("greeting", 1, "xin chao", "chao", "chao ban", "hello", "hi", "alo", "helo", "hey", "chao shop", "chao ad"),
        new Intent("thanks", 2, "cam on", "thanks", "thank you", "tks", "cảm ơn"),
        new Intent("bye", 2, "tam biet", "bye", "goodbye", "hen gap lai"),
        new Intent("showing", 3, "phim dang chieu", "dang chieu", "phim gi", "co phim gi", "phim hay", "phim moi", "phim hom nay", "nen xem phim gi", "goi y phim", "danh sach phim"),
        new Intent("coming", 3, "phim sap chieu", "sap chieu", "sap ra mat", "khi nao chieu", "bao gio chieu", "khoi chieu", "ngay chieu"),
        new Intent("showtime", 3, "lich chieu", "suat chieu", "gio chieu", "may gio", "chieu luc", "suat nao", "con suat", "xem luc"),
        new Intent("price", 3, "gia ve", "bao nhieu tien", "gia bao nhieu", "bang gia", "ve bao nhieu", "tien ve", "gia", "phi", "bao nhieu"),
        new Intent("food", 3, "bap", "nuoc", "combo", "do an", "an vat", "doi an", "coca", "pepsi", "bap nuoc", "qua luu niem", "do uong", "thuc an"),
        new Intent("howto", 3, "dat ve", "mua ve", "cach dat", "cach mua", "huong dan dat", "dat ve nhu the nao", "mua ve online", "dat cho", "chon ghe", "book"),
        new Intent("cancel", 4, "huy ve", "hoan ve", "hoan tien", "doi ve", "tra ve", "doi suat", "doi gio", "chinh sua ve", "huy don"),
        new Intent("payment", 3, "thanh toan", "tra tien", "momo", "visa", "the ngan hang", "chuyen khoan", "tien mat", "quet the", "zalopay", "vnpay"),
        new Intent("contact", 3, "dia chi", "o dau", "hotline", "lien he", "so dien thoai", "gio mo cua", "mo cua", "dong cua", "rap o dau", "chi duong", "may rap", "co may rap", "cac rap", "sdt", "email"),
        new Intent("age", 3, "do tuoi", "c13", "c16", "c18", "tre em", "tre con", "em be", "con toi", "be nho", "phan loai", "duoc xem khong", "bao nhieu tuoi", "phim p"),
        new Intent("seat", 3, "ghe", "ghe doi", "ghe vip", "ghe thuong", "so do ghe", "ngoi dau", "vi tri ngoi", "couple"),
        new Intent("ticket", 3, "ve dien tu", "ma qr", "qr", "soat ve", "nhan ve", "lay ve", "in ve", "xem lai ve", "ve cua toi", "ma ve", "vao rap", "den som"),
        new Intent("account", 3, "dang ky", "dang nhap", "tai khoan", "mat khau", "quen mat khau", "doi mat khau", "dang xuat"),
        new Intent("promo", 3, "khuyen mai", "uu dai", "giam gia", "voucher", "ma giam", "sinh vien", "thanh vien", "tich diem", "combo gia re", "re hon"),
        new Intent("room", 3, "imax", "3d", "4dx", "2d", "phong chieu", "dinh dang", "phu de", "long tieng", "thuyet minh", "dolby")
    );

    /** Từ báo hiệu khách đang phản ánh / phàn nàn. */
    private static final String[] COMPLAINT = {
        "phan anh", "khieu nai", "buc xuc", "buc minh", "that vong", "te qua", "te hai", "khong hai long", "kem qua", "do qua",
        "lua dao", "mat tien", "bi tru tien", "tru tien", "tru 2 lan", "tru hai lan", "thai do", "vo le", "cau co", "khong lich su",
        "on ao", "khong nhan duoc", "chua nhan duoc", "chua thay ve", "khong thay ve", "bi loi", "bao loi", "loi he thong", "loi web",
        "khong vao duoc", "khong dat duoc", "khong thanh toan duoc", "khong chon duoc", "chon khong duoc", "khong bam duoc", "bi treo", "bi do",
        "mat ve sinh", "ve sinh kem", "khong sach", "ban thiu", "co mui", "hoi thoi", "qua nong", "qua lanh", "may lanh", "am thanh", "hinh anh mo",
        "mat hinh", "mat tieng", "ghe hong", "ghe gay", "ghe ban", "hu hong", "xuong cap", "chat luong kem", "chat luong te", "mat quyen loi",
        "dat nham", "bi nham", "bi mat ve", "ve bi huy", "bi huy ve", "bi tu choi", "chua duoc hoan", "chua hoan tien", "khong duoc hoan",
        "chiu khong noi", "qua te", "rat te", "that dang", "bi thieu", "thieu bap", "sai gia", "bi chan", "cho lau", "doi lau", "tre gio", "phan hoi"
    };

    // ------------------------------------------------------------------ API
    public ChatReply answer(String raw, String ctx, Integer lastMovieId, int[] newMovieId) {
        String msg = raw == null ? "" : raw.trim();
        if (msg.isEmpty()) return welcome();
        String t = norm(msg);

        // 1. Phản ánh / khiếu nại có ưu tiên cao nhất
        if (containsAny(t, COMPLAINT)) return complaint(t, ctx);

        // 2. Có nhắc tên một phim cụ thể?
        List<Movie> allMovies = movieDAO.getAll();
        Movie movie = findMovie(t, allMovies);
        if (movie != null) newMovieId[0] = movie.getMovieId();
        else if (lastMovieId != null && followsUpOnMovie(t)) {
            for (Movie m : allMovies) if (m.getMovieId() == lastMovieId) { movie = m; break; }
        }

        String intent = detectIntent(t);
        if (movie != null && (intent == null || "showtime".equals(intent) || "showing".equals(intent) || "coming".equals(intent) || "price".equals(intent)
                || "age".equals(intent) || "room".equals(intent))) {
            if ("showtime".equals(intent)) return showtimesOf(movie, t, ctx);
            if ("price".equals(intent)) return price(ctx).suggest("Lịch chiếu " + shortTitle(movie), "Cách đặt vé");
            return movieInfo(movie, ctx);
        }
        if (intent == null) {
            // Không rõ ý: thử hiểu là hỏi giờ chiếu nếu có từ "hom nay / ngay mai"
            if (containsAny(t, "hom nay", "ngay mai", "toi nay", "cuoi tuan")) return schedule(t, ctx);
            return fallback();
        }

        switch (intent) {
            case "greeting": return welcome();
            case "thanks":   return new ChatReply("Không có gì ạ! Nếu cần thêm thông tin, bạn cứ nhắn cho mình nhé. 🎬").suggest("Phim đang chiếu", "Lịch chiếu hôm nay");
            case "bye":      return new ChatReply("Cảm ơn bạn đã ghé Cinema Đông Á. Chúc bạn xem phim vui vẻ! 🍿");
            case "showing":  return showing(ctx);
            case "coming":   return coming(ctx);
            case "showtime": return schedule(t, ctx);
            case "price":    return price(ctx);
            case "food":     return food(ctx);
            case "howto":    return howTo(ctx);
            case "cancel":   return cancel(ctx);
            case "payment":  return payment();
            case "contact":  return contact();
            case "age":      return age();
            case "seat":     return seat();
            case "ticket":   return ticket(ctx);
            case "account":  return account(t, ctx);
            case "promo":    return promo(ctx);
            case "room":     return rooms(ctx);
            default:         return fallback();
        }
    }

    public ChatReply welcome() {
        return new ChatReply("Xin chào! Mình là trợ lý ảo của Cinema Đông Á 🎬\nMình có thể giúp bạn xem phim đang chiếu, giờ chiếu, giá vé, bắp nước, cách đặt/hủy vé, hoặc tiếp nhận phản ánh của bạn. Bạn cần mình giúp gì ạ?")
            .suggest("Phim đang chiếu", "Lịch chiếu hôm nay", "Giá vé", "Cách đặt vé", "Bắp nước", "Hủy vé & hoàn tiền", "Địa chỉ & giờ mở cửa", "Tôi muốn phản ánh");
    }

    // ------------------------------------------------------------------ các câu trả lời
    private ChatReply showing(String ctx) {
        List<Movie> list = movieDAO.getByStatus("SHOWING");
        if (list.isEmpty()) return new ChatReply("Hiện rạp chưa có phim đang chiếu. Bạn xem thử mục phim sắp chiếu nhé!").suggest("Phim sắp chiếu");
        StringBuilder sb = new StringBuilder("Các phim đang chiếu tại Cinema Đông Á:\n");
        int n = 0;
        for (Movie m : list) {
            if (++n > 8) { sb.append("… và một số phim khác.\n"); break; }
            sb.append("• ").append(m.getTitle()).append(" (").append(m.getAgeRating()).append(", ").append(m.getDuration()).append(" phút)\n");
        }
        sb.append("Gõ tên phim để xem chi tiết và giờ chiếu nhé.");
        return new ChatReply(sb.toString()).link("Xem tất cả phim đang chiếu", ctx + "/movies?status=SHOWING").suggest("Lịch chiếu hôm nay", "Phim sắp chiếu");
    }

    private ChatReply coming(String ctx) {
        List<Movie> list = movieDAO.getByStatus("COMING_SOON");
        if (list.isEmpty()) return new ChatReply("Hiện chưa có phim sắp chiếu mới. Bạn quay lại sau nhé!").suggest("Phim đang chiếu");
        list.sort(Comparator.comparing(Movie::getReleaseDate, Comparator.nullsLast(Comparator.naturalOrder())));
        StringBuilder sb = new StringBuilder("Các phim sắp chiếu:\n");
        int n = 0;
        for (Movie m : list) {
            if (++n > 8) break;
            sb.append("• ").append(m.getTitle()).append(" – khởi chiếu ").append(vnDate(m.getReleaseDate())).append("\n");
        }
        return new ChatReply(sb.toString().trim()).link("Xem phim sắp chiếu", ctx + "/movies?status=COMING_SOON").suggest("Phim đang chiếu");
    }

    private ChatReply movieInfo(Movie m, String ctx) {
        StringBuilder sb = new StringBuilder("🎬 ").append(m.getTitle()).append("\n");
        sb.append("• Thể loại: ").append(nz(m.getGenre())).append("\n");
        sb.append("• Thời lượng: ").append(m.getDuration()).append(" phút\n");
        sb.append("• Độ tuổi: ").append(ageText(m.getAgeRating())).append("\n");
        if (m.getDirector() != null && !m.getDirector().isBlank() && !m.getDirector().contains("cập nhật")) sb.append("• Đạo diễn: ").append(m.getDirector()).append("\n");
        if (m.getActors() != null && !m.getActors().isBlank() && !m.getActors().contains("cập nhật")) sb.append("• Diễn viên: ").append(m.getActors()).append("\n");
        sb.append("• Khởi chiếu: ").append(vnDate(m.getReleaseDate())).append("\n");
        sb.append("• Trạng thái: ").append(statusText(m.getStatus()));
        ChatReply r = new ChatReply(sb.toString()).link("Xem chi tiết & chọn suất", ctx + "/movie?id=" + m.getMovieId());
        if ("SHOWING".equals(m.getStatus())) r.suggest("Lịch chiếu " + shortTitle(m), "Giá vé", "Cách đặt vé");
        return r;
    }

    private ChatReply showtimesOf(Movie m, String t, String ctx) {
        LocalDate day = containsAny(t, "ngay mai", "mai") ? LocalDate.now().plusDays(1) : LocalDate.now();
        List<Showtime> list = showtimeDAO.getUpcomingByMovieOnDate(m.getMovieId(), day);
        if (day.equals(LocalDate.now())) list.removeIf(Showtime::isPast);
        if (list.isEmpty() && day.equals(LocalDate.now())) {
            day = day.plusDays(1);
            list = showtimeDAO.getUpcomingByMovieOnDate(m.getMovieId(), day);
            if (!list.isEmpty()) return listShowtimes(m, list, "Hôm nay phim đã hết suất. Lịch chiếu " + vnDate(day) + ":", ctx);
        }
        if (list.isEmpty()) {
            return new ChatReply("Hiện chưa có suất chiếu của \"" + m.getTitle() + "\" trong ngày này. Bạn thử xem ngày khác trong trang Lịch chiếu nhé.")
                .link("Mở trang Lịch chiếu", ctx + "/schedule?date=" + day);
        }
        return listShowtimes(m, list, "Lịch chiếu \"" + m.getTitle() + "\" ngày " + vnDate(day) + ":", ctx);
    }

    private ChatReply listShowtimes(Movie m, List<Showtime> list, String head, String ctx) {
        // nhóm theo rạp + định dạng
        Map<String, List<String>> g = new LinkedHashMap<>();
        for (Showtime s : list) g.computeIfAbsent(s.getRoomType() + " – " + s.getCinemaName(), k -> new ArrayList<>()).add(s.getStartText());
        StringBuilder sb = new StringBuilder(head).append("\n");
        for (Map.Entry<String, List<String>> e : g.entrySet()) sb.append("• ").append(e.getKey()).append(": ").append(String.join(", ", e.getValue())).append("\n");
        sb.append("Bấm nút bên dưới để chọn suất và đặt ghế.");
        return new ChatReply(sb.toString()).link("Chọn suất & đặt vé", ctx + "/movie?id=" + m.getMovieId() + "#showtimes").suggest("Giá vé", "Cách đặt vé");
    }

    private ChatReply schedule(String t, String ctx) {
        LocalDate day = containsAny(t, "ngay mai") ? LocalDate.now().plusDays(1) : LocalDate.now();
        List<Showtime> list = showtimeDAO.getByDate(day, null);
        if (day.equals(LocalDate.now())) list.removeIf(Showtime::isPast);
        Set<String> titles = new LinkedHashSet<>();
        for (Showtime s : list) titles.add(s.getMovieTitle());
        StringBuilder sb = new StringBuilder();
        if (titles.isEmpty()) sb.append("Ngày ").append(vnDate(day)).append(" hiện chưa còn suất chiếu nào.");
        else {
            sb.append("Ngày ").append(vnDate(day)).append(" có ").append(list.size()).append(" suất chiếu của ").append(titles.size()).append(" phim:\n");
            int n = 0;
            for (String ti : titles) { if (++n > 6) { sb.append("…\n"); break; } sb.append("• ").append(ti).append("\n"); }
            sb.append("Gõ tên phim để xem chi tiết giờ chiếu, hoặc mở trang Lịch chiếu.");
        }
        return new ChatReply(sb.toString().trim()).link("Mở trang Lịch chiếu", ctx + "/schedule?date=" + day).suggest("Phim đang chiếu", "Giá vé");
    }

    private ChatReply price(String ctx) {
        Map<String, BigDecimal> base = new TreeMap<>();
        for (int d = 0; d < 2; d++)
            for (Showtime s : showtimeDAO.getByDate(LocalDate.now().plusDays(d), null))
                base.merge(s.getRoomType(), s.getBasePrice(), BigDecimal::min);
        if (base.isEmpty()) { base.put("2D", new BigDecimal(75000)); base.put("3D", new BigDecimal(85000)); base.put("IMAX", new BigDecimal(95000)); base.put("4DX", new BigDecimal(110000)); }
        StringBuilder sb = new StringBuilder("Giá vé (ghế thường) theo loại phòng:\n");
        for (Map.Entry<String, BigDecimal> e : base.entrySet()) sb.append("• ").append(e.getKey()).append(": ").append(money(e.getValue())).append("\n");
        sb.append("Phụ thu: ghế VIP +").append(money(PricingUtil.VIP_SURCHARGE)).append("; ghế đôi (2 người) = 2 × giá vé + ").append(money(PricingUtil.COUPLE_SURCHARGE)).append(".\n");
        sb.append("Giá chính xác hiển thị ở bước chọn ghế và có thể khác nhau theo suất chiếu.");
        return new ChatReply(sb.toString()).suggest("Cách đặt vé", "Bắp nước", "Thông tin ghế");
    }

    private ChatReply food(String ctx) {
        Map<String, List<Product>> g = productDAO.getActiveGrouped();
        if (g.isEmpty()) return new ChatReply("Hiện quầy bắp nước chưa có sản phẩm mở bán. Bạn vui lòng quay lại sau nhé!");
        String[] names = {"COMBO", "POPCORN", "DRINK", "MERCH"};
        String[] labels = {"Combo", "Bắp", "Nước", "Quà lưu niệm"};
        StringBuilder sb = new StringBuilder("Quầy bắp nước & quà lưu niệm:\n");
        for (int i = 0; i < names.length; i++) {
            List<Product> ps = g.get(names[i]);
            if (ps == null || ps.isEmpty()) continue;
            sb.append("▸ ").append(labels[i]).append(": ");
            List<String> items = new ArrayList<>();
            int c = 0;
            for (Product p : ps) { if (++c > 4) { items.add("…"); break; } items.add(p.getName() + " " + money(p.getPrice())); }
            sb.append(String.join("; ", items)).append("\n");
        }
        sb.append("Bạn có thể chọn mua kèm vé ở bước chọn ghế và nhận tại quầy bắp nước khi đến rạp.");
        return new ChatReply(sb.toString()).suggest("Cách đặt vé", "Giá vé");
    }

    private ChatReply howTo(String ctx) {
        return new ChatReply("Đặt vé online chỉ với vài bước:\n" +
            "1. Đăng nhập (hoặc đăng ký tài khoản mới).\n" +
            "2. Chọn phim ở mục Phim đang chiếu hoặc Lịch chiếu, rồi bấm giờ chiếu bạn muốn.\n" +
            "3. Chọn ghế trên sơ đồ (ghế thường, VIP, ghế đôi) và thêm bắp nước nếu cần.\n" +
            "4. Xác nhận thanh toán. Vé điện tử kèm mã QR nằm trong mục \"Vé của tôi\".\n" +
            "5. Đến rạp, đưa mã QR cho nhân viên soát vé.")
            .link("Xem lịch chiếu", ctx + "/schedule").link("Đăng nhập", ctx + "/login").suggest("Giá vé", "Hủy vé & hoàn tiền");
    }

    private ChatReply cancel(String ctx) {
        return new ChatReply("Chính sách hủy vé:\n" +
            "• Vé đặt online đã thanh toán: bạn tự hủy trong mục \"Vé của tôi\" nếu còn cách giờ chiếu ít nhất 60 phút.\n" +
            "• Vé mua tại quầy: khách không tự hủy online được, vui lòng nhờ nhân viên tại quầy xử lý (trước giờ chiếu).\n" +
            "• Đã quá hạn hủy hoặc gặp sự cố khi hủy: gọi hotline " + HOTLINE + " để được hỗ trợ.\n" +
            "Hệ thống chưa hỗ trợ đổi suất trực tiếp: bạn hủy vé cũ (nếu còn hạn) rồi đặt suất mới.")
            .link("Mở Vé của tôi", ctx + "/account/tickets").suggest("Cách đặt vé", "Tôi muốn phản ánh");
    }

    private ChatReply payment() {
        return new ChatReply("Hình thức thanh toán:\n" +
            "• Online: thanh toán khi xác nhận đặt vé trên website, vé điện tử có hiệu lực ngay sau khi thanh toán thành công.\n" +
            "• Tại quầy: tiền mặt, thẻ hoặc chuyển khoản.\n" +
            "Nếu bị trừ tiền mà chưa nhận được vé, hãy cho mình biết để được hướng dẫn xử lý nhé.")
            .suggest("Bị trừ tiền nhưng chưa có vé", "Hủy vé & hoàn tiền");
    }

    private ChatReply contact() {
        StringBuilder sb = new StringBuilder("Thông tin liên hệ Cinema Đông Á:\n");
        for (Cinema c : cinemaDAO.getAll()) {
            sb.append("• ").append(c.getCinemaName()).append(": ").append(nz(c.getAddress())).append("\n");
        }
        sb.append("• Hotline: ").append(HOTLINE).append("\n• Giờ mở cửa: ").append(HOURS);
        return new ChatReply(sb.toString()).suggest("Lịch chiếu hôm nay", "Tôi muốn phản ánh");
    }

    private ChatReply age() {
        return new ChatReply("Phân loại độ tuổi:\n" +
            "• P: mọi lứa tuổi.\n• C13: từ 13 tuổi trở lên.\n• C16: từ 16 tuổi trở lên.\n• C18: từ 18 tuổi trở lên.\n" +
            "Rạp có thể kiểm tra giấy tờ tùy thân khi soát vé với phim C16/C18. Bạn gõ tên phim để mình cho biết độ tuổi cụ thể nhé.")
            .suggest("Phim đang chiếu");
    }

    private ChatReply seat() {
        return new ChatReply("Các loại ghế:\n" +
            "• Ghế thường: giá vé cơ bản.\n" +
            "• Ghế VIP: +" + money(PricingUtil.VIP_SURCHARGE) + ", vị trí đẹp hơn (hàng giữa/sau).\n" +
            "• Ghế đôi: dành cho 2 người, giá = 2 × giá vé + " + money(PricingUtil.COUPLE_SURCHARGE) + ".\n" +
            "Ghế bạn chọn được giữ chỗ trong lúc thanh toán; ghế đã có người đặt sẽ hiển thị màu xám.")
            .suggest("Giá vé", "Cách đặt vé");
    }

    private ChatReply ticket(String ctx) {
        return new ChatReply("Vé điện tử:\n" +
            "• Sau khi đặt thành công, vé có mã QR trong mục \"Vé của tôi\".\n" +
            "• Đến rạp, đưa mã QR cho nhân viên soát vé. Mỗi ghế chỉ được quét vào một lần.\n" +
            "• Bạn có thể vào cửa sớm tối đa 45 phút trước giờ chiếu.\n" +
            "• Nếu không thấy vé, hãy kiểm tra đã đăng nhập đúng tài khoản đặt vé chưa.")
            .link("Mở Vé của tôi", ctx + "/account/tickets").suggest("Không nhận được vé", "Hủy vé & hoàn tiền");
    }

    private ChatReply account(String t, String ctx) {
        if (containsAny(t, "quen mat khau")) {
            return new ChatReply("Hiện website chưa có chức năng tự lấy lại mật khẩu. Bạn vui lòng gọi hotline " + HOTLINE + " để được hỗ trợ cấp lại mật khẩu nhé.");
        }
        if (containsAny(t, "doi mat khau")) {
            return new ChatReply("Bạn đăng nhập rồi bấm nút \"Đổi mật khẩu\" trên thanh menu phía trên để đổi mật khẩu.").link("Đăng nhập", ctx + "/login");
        }
        return new ChatReply("Bạn bấm \"Đăng nhập\" ở góc phải màn hình. Chưa có tài khoản thì chọn Đăng ký, điền họ tên, tên đăng nhập, mật khẩu là dùng được ngay. Cần tài khoản để đặt vé online và xem lại vé.")
            .link("Đăng nhập", ctx + "/login").link("Đăng ký", ctx + "/register");
    }

    private ChatReply promo(String ctx) {
        return new ChatReply("Hiện hệ thống chưa có chương trình khuyến mãi nào được cài đặt sẵn. Bạn có thể xem combo bắp nước giá tiết kiệm, hoặc gọi hotline " + HOTLINE + " để hỏi ưu đãi mới nhất tại rạp nhé.")
            .suggest("Bắp nước", "Giá vé");
    }

    private ChatReply rooms(String ctx) {
        return new ChatReply("Rạp có các loại phòng chiếu: 2D (tiêu chuẩn), 3D, IMAX (màn hình lớn, âm thanh sống động) và 4DX (ghế chuyển động). Giá vé khác nhau theo loại phòng. Trang Lịch chiếu có bộ lọc theo định dạng để bạn chọn nhanh.")
            .link("Lọc lịch chiếu theo định dạng", ctx + "/schedule").suggest("Giá vé");
    }

    // ------------------------------------------------------------------ phản ánh / khiếu nại
    private ChatReply complaint(String t, String ctx) {
        String ask = "\n\nĐể xử lý nhanh, bạn cho mình biết thêm: mã đơn (dạng CDA000123), rạp – phòng – giờ chiếu và mô tả ngắn sự việc. Bạn cũng có thể gọi hotline " + HOTLINE + " (" + HOURS + ").";
        if (containsAny(t, "tru tien", "bi tru", "mat tien", "tru 2 lan", "tru hai lan", "chua hoan", "khong duoc hoan")) {
            return new ChatReply("Mình rất tiếc về sự cố thanh toán này. Bạn hãy:\n" +
                "1. Vào \"Vé của tôi\" kiểm tra xem đơn đã được tạo chưa (đôi khi vé hiện chậm vài phút).\n" +
                "2. Nếu đã bị trừ tiền nhưng không có vé, hoặc bị trừ hai lần, hãy chụp lại màn hình giao dịch.\n" +
                "3. Gửi cho nhân viên mã giao dịch và thời gian thanh toán để được đối soát và hoàn tiền nếu giao dịch không tạo được vé." + ask)
                .link("Mở Vé của tôi", ctx + "/account/tickets").suggest("Chính sách hủy vé");
        }
        if (containsAny(t, "khong nhan duoc", "chua nhan duoc", "khong thay ve", "chua thay ve", "bi mat ve", "ve bi huy", "bi huy ve")) {
            return new ChatReply("Xin lỗi vì sự bất tiện này. Bạn hãy kiểm tra mục \"Vé của tôi\" (đúng tài khoản đã đặt vé). Nếu đơn ở trạng thái đã thanh toán, mã QR sẽ có trong chi tiết vé; nếu vé bị hủy, lý do hiển thị cùng đơn." +
                ask).link("Mở Vé của tôi", ctx + "/account/tickets");
        }
        if (containsAny(t, "thai do", "vo le", "cau co", "khong lich su", "nhan vien")) {
            return new ChatReply("Cinema Đông Á chân thành xin lỗi bạn vì trải nghiệm chưa tốt về thái độ phục vụ. Phản ánh của bạn rất quan trọng để chúng tôi chấn chỉnh nhân viên." + ask);
        }
        if (containsAny(t, "may lanh", "qua nong", "qua lanh", "am thanh", "hinh anh mo", "mat hinh", "mat tieng", "ghe hong", "ghe gay", "ghe ban", "ve sinh", "khong sach", "mui", "hu hong", "xuong cap", "on ao", "ban thiu")) {
            return new ChatReply("Xin lỗi bạn vì chất lượng phòng chiếu chưa như mong đợi. Nếu bạn đang ở rạp, hãy báo ngay nhân viên gần nhất để được xử lý hoặc đổi chỗ. Phản ánh sẽ được chuyển cho bộ phận kỹ thuật/vệ sinh kiểm tra." +
                "\nBạn cho mình biết số phòng, số ghế và giờ chiếu để xác minh nhanh hơn." + ask);
        }
        if (containsAny(t, "bi loi", "bao loi", "loi he thong", "loi web", "khong vao duoc", "khong dat duoc", "khong thanh toan duoc", "khong chon duoc", "chon khong duoc", "khong bam duoc", "bi treo", "bi do")) {
            return new ChatReply("Xin lỗi vì website gặp sự cố khi bạn sử dụng. Bạn thử:\n• Tải lại trang (Ctrl + F5) và đăng nhập lại.\n• Chọn một suất chiếu khác rồi thử lại (ghế có thể vừa có người đặt).\n• Kiểm tra mục \"Vé của tôi\" xem đơn đã được tạo chưa.\nNếu vẫn lỗi, hãy gửi ảnh chụp màn hình và thông báo lỗi để chúng tôi khắc phục." + ask)
                .link("Mở Vé của tôi", ctx + "/account/tickets");
        }
        if (containsAny(t, "cho lau", "doi lau", "tre gio", "thieu bap", "sai gia", "bi thieu", "dat nham", "bi nham")) {
            return new ChatReply("Cảm ơn bạn đã phản ánh, chúng tôi xin lỗi vì sự việc này. Nhân viên sẽ kiểm tra lại đơn hàng/suất chiếu của bạn và hỗ trợ điều chỉnh hoặc hoàn tiền phần chênh lệch nếu có sai sót." + ask);
        }
        return new ChatReply("Cinema Đông Á xin lỗi vì trải nghiệm chưa tốt của bạn và cảm ơn bạn đã phản ánh. Mọi ý kiến đều được ghi nhận để cải thiện chất lượng dịch vụ." + ask)
            .suggest("Bị trừ tiền nhưng chưa có vé", "Không nhận được vé", "Hủy vé & hoàn tiền");
    }

    private ChatReply fallback() {
        return new ChatReply("Xin lỗi, mình chưa hiểu rõ câu hỏi này. Bạn thử hỏi theo các gợi ý bên dưới, gõ tên một bộ phim, hoặc gọi hotline " + HOTLINE + " để nhân viên hỗ trợ trực tiếp nhé.")
            .suggest("Phim đang chiếu", "Lịch chiếu hôm nay", "Giá vé", "Cách đặt vé", "Hủy vé & hoàn tiền", "Tôi muốn phản ánh");
    }

    // ------------------------------------------------------------------ tiện ích
    private String detectIntent(String t) {
        if (containsAny(t, "toi muon phan anh", "muon phan anh", "gop y")) return null; // xử lý riêng bên dưới
        String best = null; int bestScore = 0;
        for (Intent in : INTENTS) {
            int score = 0;
            for (String k : in.keys) if (t.contains(" " + k + " ")) score += in.weight + k.split(" ").length;
            // chào hỏi chỉ tính khi câu ngắn
            if ("greeting".equals(in.name) && t.trim().split(" ").length > 4) score = 0;
            if (score > bestScore) { bestScore = score; best = in.name; }
        }
        return best;
    }

    /** Câu hỏi nối tiếp, ví dụ: "mấy giờ chiếu?" sau khi vừa hỏi về một phim. */
    private boolean followsUpOnMovie(String t) {
        return containsAny(t, "may gio", "gio chieu", "suat chieu", "lich chieu", "khi nao", "phim nay", "phim do", "thoi luong", "bao lau", "do tuoi", "ai dong", "dao dien", "gia ve");
    }

    private Movie findMovie(String t, List<Movie> movies) {
        Movie best = null; double bestScore = 0;
        for (Movie m : movies) {
            String full = m.getTitle();
            List<String> cands = new ArrayList<>();
            cands.add(full);
            int p = full.indexOf('(');
            if (p > 0) {
                cands.add(full.substring(0, p));
                int q = full.indexOf(')', p);
                if (q > p) cands.add(full.substring(p + 1, q));
            }
            for (String c : cands) {
                String nc = norm(c).trim();
                if (nc.length() < 3) continue;
                double score = 0;
                if (t.contains(" " + nc + " ")) score = 2 + nc.length() / 100.0;
                else {
                    String[] toks = nc.split(" ");
                    int hit = 0, total = 0;
                    for (String tk : toks) {
                        if (tk.length() < 3 || STOP.contains(tk)) continue;
                        total++;
                        if (t.contains(" " + tk + " ")) hit++;
                    }
                    if (total > 0 && hit >= Math.min(2, total) && hit * 1.0 / total >= 0.6) score = hit * 1.0 / total;
                }
                if (score > bestScore) { bestScore = score; best = m; }
            }
        }
        return best;
    }

    private static final Set<String> STOP = new HashSet<>(Arrays.asList("phim", "cua", "the", "and", "tap", "phan", "mot", "cac", "nhung", "part", "ngay", "moi"));

    static String norm(String s) {
        String x = s.toLowerCase(Locale.ROOT).replace('đ', 'd');
        x = Normalizer.normalize(x, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        x = x.replaceAll("[^a-z0-9 ]", " ").replaceAll("\\s+", " ").trim();
        return " " + x + " ";
    }

    private static boolean containsAny(String t, String... keys) {
        for (String k : keys) if (t.contains(" " + k + " ")) return true;
        return false;
    }

    private static String nz(String s) { return s == null || s.isBlank() ? "đang cập nhật" : s; }

    private static String money(BigDecimal v) { return String.format("%,d", v.longValue()).replace(',', '.') + "đ"; }

    private static String vnDate(LocalDate d) {
        return d == null ? "đang cập nhật" : String.format("%02d/%02d/%d", d.getDayOfMonth(), d.getMonthValue(), d.getYear());
    }

    private static String statusText(String s) {
        if ("SHOWING".equals(s)) return "Đang chiếu";
        if ("COMING_SOON".equals(s)) return "Sắp chiếu";
        return "Ngừng chiếu";
    }

    private static String ageText(String a) {
        if (a == null) return "đang cập nhật";
        switch (a) {
            case "P": return "P – mọi lứa tuổi";
            case "C13": return "C13 – từ 13 tuổi";
            case "C16": return "C16 – từ 16 tuổi";
            case "C18": return "C18 – từ 18 tuổi";
            default: return a;
        }
    }

    private static String shortTitle(Movie m) {
        String t = m.getTitle();
        int p = t.indexOf('(');
        return (p > 0 ? t.substring(0, p) : t).trim();
    }
}
