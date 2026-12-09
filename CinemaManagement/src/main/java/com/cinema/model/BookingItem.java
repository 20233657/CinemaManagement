package com.cinema.model;

import java.math.BigDecimal;

/** Một dòng bắp nước / quà lưu niệm trong đơn. */
public class BookingItem {
    private String name;
    private String category;
    private int quantity;
    private BigDecimal unitPrice;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public BigDecimal getLineTotal() { return unitPrice.multiply(new BigDecimal(quantity)); }
}
