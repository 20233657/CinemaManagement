package com.cinema.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class Booking {
    private int bookingId;
    private int userId;               // 0 = khách vãng lai không tài khoản
    private String customerName;
    private String customerPhone;
    private String customerUsername;  // tên đăng nhập nếu khách có tài khoản
    private int showtimeId;
    private String movieTitle;
    private String showDate;
    private String startTime;
    private String roomName;
    private String roomType;
    private String cinemaName;
    private String cinemaAddress;
    private String cinemaHotline;
    private LocalDateTime bookingDate;
    private BigDecimal totalAmount;
    private String status;
    private String channel;           // ONLINE | COUNTER
    private String paymentMethod;     // ONLINE | CASH | CARD | TRANSFER
    private int staffId;
    private String staffName;
    private List<Seat> seats;
    private List<BookingItem> items;
    private boolean cancellable;
    private String cancelReason;

    public Booking() {}

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }
    public String getCustomerUsername() { return customerUsername; }
    public void setCustomerUsername(String customerUsername) { this.customerUsername = customerUsername; }
    public int getShowtimeId() { return showtimeId; }
    public void setShowtimeId(int showtimeId) { this.showtimeId = showtimeId; }
    public String getMovieTitle() { return movieTitle; }
    public void setMovieTitle(String movieTitle) { this.movieTitle = movieTitle; }
    public String getShowDate() { return showDate; }
    public void setShowDate(String showDate) { this.showDate = showDate; }
    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }
    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }
    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }
    public String getCinemaName() { return cinemaName; }
    public void setCinemaName(String cinemaName) { this.cinemaName = cinemaName; }
    public String getCinemaAddress() { return cinemaAddress; }
    public void setCinemaAddress(String cinemaAddress) { this.cinemaAddress = cinemaAddress; }
    public String getCinemaHotline() { return cinemaHotline; }
    public void setCinemaHotline(String cinemaHotline) { this.cinemaHotline = cinemaHotline; }
    public LocalDateTime getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDateTime bookingDate) { this.bookingDate = bookingDate; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getChannel() { return channel; }
    public void setChannel(String channel) { this.channel = channel; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public int getStaffId() { return staffId; }
    public void setStaffId(int staffId) { this.staffId = staffId; }
    public String getStaffName() { return staffName; }
    public void setStaffName(String staffName) { this.staffName = staffName; }
    public List<Seat> getSeats() { return seats; }
    public void setSeats(List<Seat> seats) { this.seats = seats; }

    public List<BookingItem> getItems() { return items; }
    public void setItems(List<BookingItem> items) { this.items = items; }
    public boolean isCancellable() { return cancellable; }
    public void setCancellable(boolean cancellable) { this.cancellable = cancellable; }
    public String getCancelReason() { return cancelReason; }
    public void setCancelReason(String cancelReason) { this.cancelReason = cancelReason; }

    public BigDecimal getSeatsTotal() {
        BigDecimal t = BigDecimal.ZERO;
        if (seats != null) for (Seat s : seats) if (s.getPrice() != null) t = t.add(s.getPrice());
        return t;
    }

    public BigDecimal getItemsTotal() {
        BigDecimal t = BigDecimal.ZERO;
        if (items != null) for (BookingItem i : items) t = t.add(i.getLineTotal());
        return t;
    }

    public boolean isHasItems() { return items != null && !items.isEmpty(); }

    // ----- Các hàm tiện ích để hiển thị trên vé / hóa đơn -----

    /** Mã vé in trên vé, ví dụ CDA000123 */
    public String getTicketCode() { return String.format("CDA%06d", bookingId); }

    public String getShowDateText() {
        try {
            return LocalDate.parse(showDate).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        } catch (Exception e) {
            return showDate;
        }
    }

    public String getStartTimeText() {
        return (startTime != null && startTime.length() >= 5) ? startTime.substring(0, 5) : startTime;
    }

    public String getBookingDateText() {
        return bookingDate == null ? "" : bookingDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    public String getChannelText() {
        return "COUNTER".equals(channel) ? "Mua tại quầy" : "Đặt online";
    }

    public String getPaymentText() {
        if (paymentMethod == null) return "";
        switch (paymentMethod) {
            case "CASH": return "Tiền mặt";
            case "CARD": return "Thẻ";
            case "TRANSFER": return "Chuyển khoản";
            default: return "Thanh toán online";
        }
    }

    public String getSeatListText() {
        if (seats == null || seats.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < seats.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(seats.get(i).getSeatCode());
        }
        return sb.toString();
    }

    public boolean isGuestWithoutAccount() { return userId == 0; }
}
