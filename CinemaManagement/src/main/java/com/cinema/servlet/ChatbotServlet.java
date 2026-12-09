package com.cinema.servlet;

import com.cinema.chatbot.AiChatService;
import com.cinema.chatbot.ChatReply;
import com.cinema.chatbot.ChatbotConfig;
import com.cinema.chatbot.ChatbotService;
import com.cinema.model.User;
import com.google.gson.Gson;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Endpoint của chatbot: nhận câu hỏi (POST message=...), trả JSON {reply, suggestions, links}.
 * Có API key => dùng AI (Claude) truy xuất CSDL; lỗi mạng / hết hạn mức / chưa có key => bộ trả lời từ khóa.
 */
@WebServlet(name = "ChatbotServlet", urlPatterns = {"/chatbot"}, loadOnStartup = 1)
public class ChatbotServlet extends HttpServlet {

    /** Mỗi phiên tối đa bấy nhiêu lượt hỏi AI trong 10 phút (tránh bị spam làm tốn tiền API). */
    private static final int MAX_AI_PER_10_MIN = 20;
    private static final int MAX_HISTORY_MSGS = 12;

    private final ChatbotService keywordBot = new ChatbotService();
    private final AiChatService ai = new AiChatService();
    private final Gson gson = new Gson();
    /** Lỗi AI gần nhất (để chẩn đoán qua /chatbot?debug=1). */
    private static volatile String lastAiError = "(chưa có lỗi)";

    @Override
    public void init() throws ServletException {
        ChatbotConfig.load(getServletContext());
    }

    @Override
    @SuppressWarnings("unchecked")
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        String msg = req.getParameter("message");
        if (msg == null || msg.isBlank()) { resp.getWriter().write(gson.toJson(keywordBot.welcome())); return; }
        msg = msg.trim();
        if (msg.length() > 300) msg = msg.substring(0, 300);

        HttpSession ss = req.getSession();
        User user = (User) ss.getAttribute("user");
        ChatReply r = null;
        String diag = null;

        // Câu có sẵn (nút gợi ý) trả lời tức thì bằng bộ từ khóa; câu tự do mới dùng AI (chậm hơn nhưng hiểu câu phức tạp)
        boolean quick = isQuickQuestion(msg);
        if (!quick && ChatbotConfig.aiEnabled() && allowAi(ss)) {
            List<String[]> history = (List<String[]>) ss.getAttribute("chatHistory");
            if (history == null) history = new ArrayList<>();
            try {
                r = ai.answer(msg, history, user, req.getContextPath());
                history.add(new String[]{"user", msg});
                history.add(new String[]{"assistant", r.reply});
                while (history.size() > MAX_HISTORY_MSGS) history.remove(0);
                ss.setAttribute("chatHistory", history);
            } catch (Exception e) {
                lastAiError = new java.util.Date() + " - " + e;
                diag = "AI lỗi: " + e;
                if (String.valueOf(e).contains("not allowed to use model") && ChatbotConfig.debug() && isLocal(req))
                    diag += "\nCác model key này được dùng: " + ai.listModels() + "\n=> chép 1 tên vào ai.model= trong WEB-INF/chatbot.properties";
                System.err.println("[Chatbot] AI lỗi, chuyển sang trả lời theo từ khóa: " + e);
                r = null;
            }
        }

        if (quick) diag = null;
        else if (!ChatbotConfig.aiEnabled()) diag = "AI đang TẮT: chưa đọc được API key trong WEB-INF/chatbot.properties (ai.api.key).";
        else if (diag == null && r == null) diag = "AI bị giới hạn tần suất (quá 20 câu / 10 phút), tạm dùng trả lời từ khóa.";

        if (r == null) {
            Integer last = (Integer) ss.getAttribute("chatMovieId");
            int[] found = {-1};
            try {
                r = keywordBot.answer(msg, req.getContextPath(), last, found);
            } catch (RuntimeException e) {
                e.printStackTrace();
                r = new ChatReply("Xin lỗi, hệ thống đang bận. Bạn vui lòng thử lại sau hoặc gọi hotline 1900 2606 nhé.");
            }
            if (found[0] > 0) ss.setAttribute("chatMovieId", found[0]);
        }
        // Chế độ dev: chỉ khi mở từ chính máy chạy server, hiện luôn lý do AI không chạy ngay trong khung chat
        if (diag != null && ChatbotConfig.debug() && isLocal(req)) r.reply = r.reply + "\n\n⚠ [Chẩn đoán - chỉ hiện trên localhost] " + diag;
        resp.getWriter().write(gson.toJson(r));
    }

    private static final java.util.Set<String> QUICK = new java.util.HashSet<>(java.util.Arrays.asList(
        "phim đang chiếu", "phim sắp chiếu", "lịch chiếu hôm nay", "giá vé", "cách đặt vé", "bắp nước", "hủy vé & hoàn tiền",
        "địa chỉ & giờ mở cửa", "tôi muốn phản ánh", "chính sách hủy vé", "thông tin ghế", "bị trừ tiền nhưng chưa có vé", "không nhận được vé"));

    private static boolean isQuickQuestion(String msg) {
        String m = msg.trim().toLowerCase();
        return QUICK.contains(m) || (m.startsWith("lịch chiếu ") && m.length() < 60);
    }

    private static boolean isLocal(HttpServletRequest req) {
        String ip = req.getRemoteAddr();
        return "127.0.0.1".equals(ip) || "0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        String dbg = req.getParameter("debug");
        if (dbg != null) {
            // Chẩn đoán: chỉ cho phép mở từ chính máy chạy server (localhost), không lộ API key.
            String ip = req.getRemoteAddr();
            boolean local = "127.0.0.1".equals(ip) || "0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip);
            java.util.Map<String, Object> info = new java.util.LinkedHashMap<>();
            if (!local) { info.put("error", "Chỉ xem được từ máy chạy server"); resp.getWriter().write(gson.toJson(info)); return; }
            info.put("aiEnabled", ChatbotConfig.aiEnabled());
            info.put("model", ChatbotConfig.model());
            info.put("baseUrl", ChatbotConfig.baseUrl());
            info.put("style", ChatbotConfig.style());
            info.put("keyLength", ChatbotConfig.apiKey().length());
            info.put("lastAiError", lastAiError);
            if ("ping".equals(dbg) && ChatbotConfig.aiEnabled()) info.put("ping", ai.ping());
            if ("models".equals(dbg) && ChatbotConfig.aiEnabled()) info.put("modelsAllowedForThisKey", ai.listModels());
            if ("test".equals(dbg) && ChatbotConfig.aiEnabled()) {
                try {
                    ChatReply r = ai.answer("Hiện rạp có những phim nào đang chiếu? Trả lời ngắn.", new ArrayList<>(), null, req.getContextPath());
                    info.put("testResult", "OK");
                    info.put("testReply", r.reply);
                } catch (Exception e) {
                    info.put("testResult", "LỖI");
                    info.put("testError", String.valueOf(e));
                }
            }
            resp.getWriter().write(gson.toJson(info));
            return;
        }
        resp.getWriter().write(gson.toJson(keywordBot.welcome()));
    }

    /** Giới hạn tần suất gọi AI theo phiên. */
    @SuppressWarnings("unchecked")
    private boolean allowAi(HttpSession ss) {
        long now = System.currentTimeMillis();
        List<Long> times = (List<Long>) ss.getAttribute("chatAiTimes");
        if (times == null) times = new ArrayList<>();
        times.removeIf(t -> now - t > 10 * 60 * 1000L);
        if (times.size() >= MAX_AI_PER_10_MIN) { ss.setAttribute("chatAiTimes", times); return false; }
        times.add(now);
        ss.setAttribute("chatAiTimes", times);
        return true;
    }
}
