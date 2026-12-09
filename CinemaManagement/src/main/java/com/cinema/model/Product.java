package com.cinema.model;

import java.math.BigDecimal;

/** Bắp nước, combo, quà lưu niệm (bảng combos). */
public class Product {
    private int productId;
    private String name;
    private String description;
    private BigDecimal price;
    private String imageUrl;
    private String category;   // COMBO | POPCORN | DRINK | MERCH
    private Integer stock;     // null = không giới hạn
    private boolean active;

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    /** Ảnh hiển thị: ảnh riêng hoặc ảnh mặc định theo loại. */
    public String getImage() {
        if (imageUrl != null && !imageUrl.trim().isEmpty()) return imageUrl;
        return "/assets/img/products/default-" + (category == null ? "combo" : category.toLowerCase()) + ".svg";
    }

    public boolean isSoldOut() { return stock != null && stock <= 0; }
    public int getMaxQty() { return stock == null ? 20 : Math.min(20, Math.max(stock, 0)); }

    public String getCategoryText() { return categoryText(category); }

    public static String categoryText(String c) {
        if (c == null) return "";
        switch (c) {
            case "COMBO": return "Combo";
            case "POPCORN": return "Bắp rang";
            case "DRINK": return "Nước uống";
            case "MERCH": return "Quà lưu niệm";
            default: return c;
        }
    }
}
