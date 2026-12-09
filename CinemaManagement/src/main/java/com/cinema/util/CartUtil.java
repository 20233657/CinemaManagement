package com.cinema.util;

import jakarta.servlet.http.HttpServletRequest;

import java.util.LinkedHashMap;
import java.util.Map;

/** Đọc danh sách bắp nước / quà từ form: các ô có tên qty_<productId>. */
public class CartUtil {

    public static final int MAX_QTY = 20;

    public static Map<Integer, Integer> parseItems(HttpServletRequest req) {
        Map<Integer, Integer> items = new LinkedHashMap<>();
        for (Map.Entry<String, String[]> e : req.getParameterMap().entrySet()) {
            String key = e.getKey();
            if (!key.startsWith("qty_") || e.getValue().length == 0) continue;
            try {
                int id = Integer.parseInt(key.substring(4));
                int qty = Integer.parseInt(e.getValue()[0].trim());
                if (qty > 0) items.put(id, Math.min(qty, MAX_QTY));
            } catch (NumberFormatException ex) {
                // bỏ qua giá trị sai
            }
        }
        return items;
    }
}
