<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Đơn đặt vé - Admin</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css?v=glass10">
</head>
<body>
<jsp:include page="/views/common/header.jsp" />

<div class="admin-wrapper">
  <jsp:include page="/views/common/admin_sidebar.jsp" />

  <div class="admin-content">
    <h2 class="section-title">Tất cả đơn đặt vé</h2>

    <table class="data-table">
      <thead>
        <tr><th>Mã đơn</th><th>Kênh</th><th>Khách hàng</th><th>Phim</th><th>Phòng</th><th>Suất chiếu</th><th>Tổng tiền</th><th>Trạng thái</th></tr>
      </thead>
      <tbody>
        <c:forEach var="b" items="${bookings}">
          <tr>
            <td>#${b.bookingId}</td>
            <td>${b.channelText}</td>
            <td>${b.customerName}</td>
            <td>${b.movieTitle}</td>
            <td>${b.roomName}</td>
            <td>${b.showDate} - ${b.startTime}</td>
            <td><fmt:formatNumber value="${b.totalAmount}" type="number"/> đ</td>
            <td><span class="status-pill status-${fn:toLowerCase(b.status)}">${b.status}</span></td>
          </tr>
        </c:forEach>
        <c:if test="${empty bookings}">
          <tr><td colspan="8" class="empty-state">Chưa có đơn đặt vé nào.</td></tr>
        </c:if>
      </tbody>
    </table>
  </div>
</div>

<jsp:include page="/views/common/footer.jsp" />
</body>
</html>
