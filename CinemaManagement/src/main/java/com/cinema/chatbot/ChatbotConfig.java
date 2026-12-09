package com.cinema.chatbot;

import jakarta.servlet.ServletContext;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Cấu hình chatbot AI, đọc từ WEB-INF/chatbot.properties (nằm trong WEB-INF nên khách không tải được).
 * Không có API key => chatbot dùng bộ trả lời từ khóa.
 */
public final class ChatbotConfig {

    private static volatile String apiKey = "";
    private static volatile String model = "claude-haiku-5-5";
    private static volatile String baseUrl = "https://api.anthropic.com/v1";
    private static volatile String style = "auto"; // auto | anthropic | openai
    private static volatile boolean debug = true;

    private ChatbotConfig() {}

    public static void load(ServletContext ctx) {
        Properties p = new Properties();
        try (InputStream in = ctx.getResourceAsStream("/WEB-INF/chatbot.properties")) {
            if (in != null) p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (Exception e) {
            System.err.println("[Chatbot] Không đọc được chatbot.properties: " + e.getMessage());
        }
        String key = first(p, "ai.api.key", "anthropic.api.key");
        if (key.isEmpty()) {
            String env = System.getenv("ANTHROPIC_API_KEY");
            if (env != null) key = env.trim();
        }
        apiKey = key;
        String m = first(p, "ai.model", "anthropic.model");
        if (!m.isEmpty()) model = m;
        String u = first(p, "ai.base.url", "anthropic.base.url");
        if (!u.isEmpty()) baseUrl = u.replaceAll("/+$", "");
        String s = first(p, "ai.style").toLowerCase();
        if (s.equals("anthropic") || s.equals("openai") || s.equals("auto")) style = s;
        debug = !"false".equalsIgnoreCase(first(p, "ai.debug"));
        System.out.println("[Chatbot] Chế độ AI: " + (aiEnabled() ? "BẬT (model " + model + ", " + baseUrl + ", style " + style + ")"
                : "TẮT (chưa có API key, dùng trả lời theo từ khóa)"));
    }

    private static String first(Properties p, String... keys) {
        for (String k : keys) { String v = p.getProperty(k, "").trim(); if (!v.isEmpty()) return v; }
        return "";
    }

    /** Dùng cho kiểm thử. */
    public static void set(String key, String mdl, String base, String st) {
        apiKey = key; if (mdl != null) model = mdl; if (base != null) baseUrl = base.replaceAll("/+$", ""); if (st != null) style = st;
    }

    /** true: khi chạy trên localhost, nếu AI lỗi thì in lý do ngay trong khung chat để dễ sửa. */
    public static boolean debug() { return debug; }
    public static boolean aiEnabled() { return !apiKey.isEmpty(); }
    public static String apiKey() { return apiKey; }
    public static String model() { return models().get(0); }
    /** ai.model có thể ghi nhiều tên cách nhau dấu phẩy; chatbot thử lần lượt tới khi nhà cung cấp chấp nhận. */
    public static java.util.List<String> models() {
        java.util.List<String> l = new java.util.ArrayList<>();
        for (String x : model.split(",")) if (!x.trim().isEmpty()) l.add(x.trim());
        if (l.isEmpty()) l.add("claude-haiku-5-5");
        return l;
    }
    public static String baseUrl() { return baseUrl; }
    public static String style() { return style; }
}
