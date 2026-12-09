<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Vé của tôi - Cinema Đông Á</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css?v=glass10">
</head>
<body>
<jsp:include page="/views/common/header.jsp" />

<div class="container">
  <h2 class="section-title">Vé của tôi</h2>

  <table class="data-table">
    <thead>
      <tr>
        <th>Mã đơn</th><th>Phim</th><th>Phòng</th><th>Suất chiếu</th><th>Tổng tiền</th><th>Nơi mua</th><th>Trạng thái</th><th></th>
      </tr>
    </thead>
    <tbody>
      <c:forEach var="b" items="${bookings}">
        <tr>
          <td>#${b.bookingId}</td>
          <td>${b.movieTitle}</td>
          <td>${b.roomName}</td>
          <td>${b.showDate} - ${b.startTime}</td>
          <td><fmt:formatNumber value="${b.totalAmount}" type="number"/> đ</td>
          <td>${b.channelText}</td>
          <td><span class="status-pill status-${fn:toLowerCase(b.status)}">${b.status}</span></td>
          <td style="white-space:nowrap;">
            <c:if test="${b.status == 'PAID'}">
              <a class="btn-outline" style="padding:5px 12px;font-size:12px;color:var(--danger);border-color:rgba(255,122,110,.55);"
                 href="${pageContext.request.contextPath}/account/ticket?bookingId=${b.bookingId}">Xem vé</a>
            </c:if>
            <c:if test="${b.cancellable}">
              <form method="post" action="${pageContext.request.contextPath}/account/tickets"
                    onsubmit="return confirm('Bạn chắc chắn muốn hủy vé này?');">
                <input type="hidden" name="bookingId" value="${b.bookingId}">
                <button type="submit" class="btn-outline" style="padding:6px 14px;font-size:12px;">Hủy vé</button>
              </form>
            </c:if>
          </td>
        </tr>
      </c:forEach>
      <c:if test="${empty bookings}">
        <tr><td colspan="8" class="empty-state">Bạn chưa có vé nào.</td></tr>
      </c:if>
    </tbody>
  </table>
  <p style="font-size:12.5px;color:var(--muted);margin-top:12px;">Vé online được hủy tới 60 phút trước giờ chiếu. Vé mua tại quầy cần liên hệ nhân viên rạp để hủy.</p>
</div>

<jsp:include page="/views/common/footer.jsp" />
</body>
</html>
