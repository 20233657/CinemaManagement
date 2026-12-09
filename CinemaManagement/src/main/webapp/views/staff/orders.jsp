<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Đơn đã bán tại quầy</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css?v=glass10">
</head>
<body>
<jsp:include page="/views/common/header.jsp" />

<div class="admin-wrapper">
  <jsp:include page="/views/common/staff_sidebar.jsp" />

  <div class="admin-content">
    <div class="page-header">
      <h2 class="section-title" style="margin:0;">Đơn đã bán tại quầy</h2>
      <form method="get" action="${pageContext.request.contextPath}/staff/ticket" style="display:flex;gap:8px;">
        <input type="text" name="bookingId" placeholder="Nhập mã đơn / mã vé (VD: CDA000123)"
               style="width:300px;">
        <button type="submit" class="btn-red" style="padding:8px 16px;">Mở vé</button>
      </form>
    </div>

    <c:if test="${not empty sessionScope.staffMsg}">
      <div class="alert alert-success"><c:out value="${sessionScope.staffMsg}" /></div>
      <c:remove var="staffMsg" scope="session" />
    </c:if>

    <table class="data-table">
      <thead>
        <tr><th>Mã vé</th><th>Bán lúc</th><th>Phim</th><th>Suất chiếu</th><th>Khách</th><th>Tổng tiền</th><th>Thanh toán</th><th>Trạng thái</th><th></th></tr>
      </thead>
      <tbody>
        <c:forEach var="b" items="${bookings}">
          <tr>
            <td><b>${b.ticketCode}</b></td>
            <td>${b.bookingDateText}</td>
            <td><c:out value="${b.movieTitle}" /></td>
            <td>${b.showDateText} - ${b.startTimeText}</td>
            <td>
              <c:out value="${b.customerName}" />
              <c:if test="${not b.guestWithoutAccount}"><br><small style="color:var(--muted);">@<c:out value="${b.customerUsername}" /></small></c:if>
            </td>
            <td><fmt:formatNumber value="${b.totalAmount}" type="number"/> đ</td>
            <td>${b.paymentText}</td>
            <td><span class="status-pill status-${fn:toLowerCase(b.status)}">${b.status}</span>
              <c:if test="${not empty b.cancelReason}"><br><small style="color:var(--muted);"><c:out value="${b.cancelReason}" /></small></c:if></td>
            <td style="white-space:nowrap;">
              <a class="btn-outline" style="padding:5px 12px;font-size:12px;color:var(--danger);border-color:rgba(255,122,110,.55);"
                 href="${pageContext.request.contextPath}/staff/ticket?bookingId=${b.bookingId}">In lại</a>
              <c:if test="${b.status == 'PAID'}">
                <form method="post" action="${pageContext.request.contextPath}/staff/orders" style="display:inline;"
                      onsubmit="var r = prompt('Lý do hủy đơn ${b.ticketCode} (bắt buộc):'); if (!r || r.trim().length < 3) { return false; } this.reason.value = r.trim(); return true;">
                  <input type="hidden" name="bookingId" value="${b.bookingId}">
                  <input type="hidden" name="reason" value="">
                  <button type="submit" class="btn-outline" style="padding:5px 12px;font-size:12px;">Hủy</button>
                </form>
              </c:if>
            </td>
          </tr>
        </c:forEach>
        <c:if test="${empty bookings}">
          <tr><td colspan="9" class="empty-state">Chưa bán vé nào tại quầy.</td></tr>
        </c:if>
      </tbody>
    </table>
  </div>
</div>

<jsp:include page="/views/common/footer.jsp" />
</body>
</html>
