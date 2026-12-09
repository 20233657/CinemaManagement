<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Vé ${booking.ticketCode}</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css?v=glass10">
  <style>
    @media print {
      .no-print, .main-header, .admin-sidebar, .site-footer, footer { display: none !important; }
      .admin-wrapper, .admin-content { display: block !important; padding: 0 !important; background: #fff !important; }
      body { background: #fff !important; }
    }
  </style>
</head>
<body>
<jsp:include page="/views/common/header.jsp" />

<div class="admin-wrapper">
  <jsp:include page="/views/common/staff_sidebar.jsp" />

  <div class="admin-content">
    <div class="no-print">
      <c:choose>
        <c:when test="${booking.status == 'PAID'}">
          <div class="alert alert-success">
            ${booking.channel == 'COUNTER' ? 'Bán vé thành công!' : 'Đơn đặt online.'} Mã đơn <b>${booking.ticketCode}</b> &mdash; ${booking.seatListText}
          </div>
        </c:when>
        <c:otherwise>
          <div class="alert alert-error">Đơn này đã bị hủy.</div>
        </c:otherwise>
      </c:choose>

      <c:if test="${not empty newAccount}">
        <div class="alert alert-success" style="line-height:1.8;">
          <b>Đã tạo tài khoản cho khách &mdash; hãy đưa thông tin này cho khách (chỉ hiện 1 lần):</b><br>
          Tên đăng nhập: <b><c:out value="${newAccount.username}" /></b> &nbsp;|&nbsp;
          Mật khẩu: <b><c:out value="${newAccount.password}" /></b><br>
          <small>Khách đăng nhập để xem vé trong mục "Vé của tôi".</small>
        </div>
      </c:if>

      <div style="display:flex;gap:10px;flex-wrap:wrap;margin-bottom:20px;">
        <c:if test="${booking.status == 'PAID'}">
          <button type="button" class="btn-red" onclick="window.print()">🖨️ In vé &amp; hóa đơn</button>
          <a class="btn-outline" style="color:var(--danger);border-color:rgba(255,122,110,.55);"
             href="${pageContext.request.contextPath}/staff/ticket?bookingId=${booking.bookingId}&download=doc">📄 Tải file Word (.doc)</a>
        </c:if>
        <a class="btn-outline"  href="${pageContext.request.contextPath}/staff/counter">+ Bán vé mới</a>
        <a class="btn-outline"  href="${pageContext.request.contextPath}/staff/orders">Danh sách đơn</a>
      </div>
    </div>

    <div class="ticket-paper"><%@ include file="/views/common/ticket_body.jspf" %></div>
  </div>
</div>

<jsp:include page="/views/common/footer.jsp" />
</body>
</html>
