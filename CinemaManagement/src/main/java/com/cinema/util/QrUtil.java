package com.cinema.util;

import com.cinema.model.Booking;
import com.cinema.model.Seat;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

/**
 * Tạo mã QR dạng bảng HTML (mỗi ô đen/trắng là 1 ô của bảng).
 * Dùng bảng thay vì ảnh để hiển thị được cả trên trang in lẫn file Word, không cần lưu file ảnh.
 */
public class QrUtil {

    public static String htmlTable(String text, int cell) {
        try {
            Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
            hints.put(EncodeHintType.MARGIN, 1);
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            BitMatrix m = new QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, 0, 0, hints);

            StringBuilder sb = new StringBuilder();
            sb.append("<table cellspacing=\"0\" cellpadding=\"0\" style=\"border-collapse:collapse;margin:0 auto;\">");
            for (int y = 0; y < m.getHeight(); y++) {
                sb.append("<tr>");
                for (int x = 0; x < m.getWidth(); x++) {
                    sb.append("<td width=\"").append(cell).append("\" height=\"").append(cell)
                      .append("\" bgcolor=\"").append(m.get(x, y) ? "#000000" : "#ffffff")
                      .append("\" style=\"width:").append(cell).append("px;height:").append(cell)
                      .append("px;font-size:1px;line-height:1px;mso-line-height-rule:exactly;\"></td>");
                }
                sb.append("</tr>");
            }
            sb.append("</table>");
            return sb.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    /** Mã QR cho từng ghế của đơn, khóa là mã ghế (A5, F2...). Nội dung QR = mã vé, ví dụ CDA000123-A5. */
    public static Map<String, String> forBooking(Booking b) {
        Map<String, String> map = new HashMap<>();
        if (b.getSeats() != null) {
            for (Seat s : b.getSeats()) {
                map.put(s.getSeatCode(), htmlTable(b.getTicketCode() + "-" + s.getSeatCode(), 4));
            }
        }
        return map;
    }
}
