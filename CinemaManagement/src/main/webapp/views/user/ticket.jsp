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
    @media print { .no-print, .main-header, .main-footer { display: none !important; } body { background: #fff !important; } }
  </style>
</head>
<body>
<jsp:include page="/views/common/header.jsp" />
<div class="container" style="max-width:760px;">
  <div class="no-print" style="display:flex;gap:10px;flex-wrap:wrap;margin-bottom:20px;">
    <c:if test="${booking.status == 'PAID'}"><button type="button" class="btn-red" onclick="window.print()">🖨️ In vé</button></c:if>
    <a class="btn-outline"  href="${pageContext.request.contextPath}/account/tickets">&larr; Vé của tôi</a>
  </div>
  <div class="ticket-paper"><%@ include file="/views/common/ticket_body.jspf" %></div>
</div>
<div class="no-print"><jsp:include page="/views/common/footer.jsp" /></div>
</body>
</html>
