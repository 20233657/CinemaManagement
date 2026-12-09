<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Đặt vé thành công</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css?v=glass10">
</head>
<body>
<jsp:include page="/views/common/header.jsp" />

<div class="container" style="max-width:600px;">
  <div class="booking-summary" style="text-align:center;">
    <div style="font-size:50px;">🎟️</div>
    <h2 style="margin:12px 0;color:var(--ok);">Đặt vé thành công!</h2>
    <p style="color:var(--muted);margin-bottom:20px;">Mã đơn hàng: <b>#${booking.bookingId}</b></p>

    <div style="text-align:left;">
      <div class="summary-row"><span>Phim</span><span><b>${booking.movieTitle}</b></span></div>
      <div class="summary-row"><span>Phòng chiếu</span><span>${booking.roomName}</span></div>
      <div class="summary-row"><span>Suất chiếu</span><span>${booking.showDate} - ${booking.startTime}</span></div>
      <div class="summary-row">
        <span>Ghế</span>
        <span>
          <c:forEach var="s" items="${booking.seats}" varStatus="st">${s.seatCode}<c:if test="${!st.last}">, </c:if></c:forEach>
        </span>
      </div>
      <c:forEach var="it" items="${booking.items}">
        <div class="summary-row"><span><c:out value="${it.name}" /> x ${it.quantity}</span><span><fmt:formatNumber value="${it.lineTotal}" type="number"/> đ</span></div>
      </c:forEach>
      <div class="summary-row total"><span>Tổng tiền</span><span><fmt:formatNumber value="${booking.totalAmount}" type="number"/> đ</span></div>
    </div>

    <div class="form-actions">
      <a class="btn-red" style="display:block;text-align:center;margin-bottom:10px;" href="${pageContext.request.contextPath}/account/ticket?bookingId=${booking.bookingId}">Xem vé &amp; mã QR</a>
      <a class="btn-outline" style="display:block;text-align:center;" href="${pageContext.request.contextPath}/account/tickets">Danh sách vé của tôi</a>
    </div>
  </div>
</div>

<jsp:include page="/views/common/footer.jsp" />
</body>
</html>
