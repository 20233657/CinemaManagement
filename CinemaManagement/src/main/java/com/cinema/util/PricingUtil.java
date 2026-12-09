package com.cinema.util;

import java.math.BigDecimal;

/**
 * Giá ghế theo loại. Chỉnh các hằng số bên dưới để đổi chính sách giá.
 *   NORMAL : giá cơ bản của suất chiếu
 *   VIP    : giá cơ bản + phụ thu
 *   COUPLE : ghế đôi cho 2 người = 2 x giá cơ bản + phụ thu
 */
public class PricingUtil {
    public static final BigDecimal VIP_SURCHARGE = new BigDecimal("15000");
    public static final BigDecimal COUPLE_SURCHARGE = new BigDecimal("20000");

    public static BigDecimal seatPrice(String seatType, BigDecimal basePrice) {
        if ("VIP".equals(seatType)) return basePrice.add(VIP_SURCHARGE);
        if ("COUPLE".equals(seatType)) return basePrice.multiply(new BigDecimal(2)).add(COUPLE_SURCHARGE);
        return basePrice;
    }
}
