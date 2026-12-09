package com.cinema.chatbot;

import java.util.ArrayList;
import java.util.List;

/** Câu trả lời của chatbot, được Gson chuyển thành JSON gửi về trình duyệt. */
public class ChatReply {
    public String reply;
    public List<String> suggestions = new ArrayList<>();
    public List<String[]> links = new ArrayList<>(); // mỗi phần tử: {nhãn, đường dẫn}

    public ChatReply(String reply) { this.reply = reply; }

    public ChatReply suggest(String... s) { for (String x : s) suggestions.add(x); return this; }
    public ChatReply link(String label, String url) { links.add(new String[]{label, url}); return this; }
}
