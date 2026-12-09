<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Tổng quan - Quản trị Cinema</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css?v=glass10">
</head>
<body>
<jsp:include page="/views/common/header.jsp" />

<div class="admin-wrapper">
  <jsp:include page="/views/common/admin_sidebar.jsp" />

  <div class="admin-content">
    <div class="page-header"><h2 class="section-title" style="margin:0;">Tổng quan hệ thống</h2></div>

    <div class="stat-cards">
      <div class="stat-card">
        <div class="value"><fmt:formatNumber value="${totalRevenue}" type="number"/> đ</div>
        <div class="label">Tổng doanh thu</div>
      </div>
      <div class="stat-card">
        <div class="value">${totalTickets}</div>
        <div class="label">Vé đã bán</div>
      </div>
      <div class="stat-card">
        <div class="value">${totalMovies}</div>
        <div class="label">Số phim trong hệ thống</div>
      </div>
      <div class="stat-card">
        <div class="value">${totalCustomers}</div>
        <div class="label">Khách hàng đăng ký</div>
      </div>
    </div>

    <h3 class="section-title">Đơn đặt vé gần đây</h3>
    <table class="data-table">
      <thead>
        <tr><th>Mã đơn</th><th>Khách hàng</th><th>Phim</th><th>Suất chiếu</th><th>Tổng tiền</th><th>Trạng thái</th></tr>
      </thead>
      <tbody>
        <c:forEach var="b" items="${recentBookings}" end="9">
          <tr>
            <td>#${b.bookingId}</td>
            <td>${b.customerName}</td>
            <td>${b.movieTitle}</td>
            <td>${b.showDate} - ${b.startTime}</td>
            <td><fmt:formatNumber value="${b.totalAmount}" type="number"/> đ</td>
            <td><span class="status-pill status-${fn:toLowerCase(b.status)}">${b.status}</span></td>
          </tr>
        </c:forEach>
        <c:if test="${empty recentBookings}">
          <tr><td colspan="6" class="empty-state">Chưa có đơn đặt vé nào.</td></tr>
        </c:if>
      </tbody>
    </table>
  </div>
</div>

<jsp:include page="/views/common/footer.jsp" />
</body>
</html>
