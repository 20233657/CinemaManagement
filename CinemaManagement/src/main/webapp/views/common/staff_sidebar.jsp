<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="uri" value="${pageContext.request.requestURI}" />
<div class="admin-sidebar no-print">
  <a href="${ctx}/staff/counter" class="${fn:contains(uri, 'counter') || fn:contains(uri, 'seats') ? 'active' : ''}">🎟️ Bán vé tại quầy</a>
  <a href="${ctx}/staff/orders" class="${fn:contains(uri, 'orders') || fn:contains(uri, 'ticket') ? 'active' : ''}">🧾 Đơn đã bán / In lại vé</a>
  <a href="${ctx}/staff/checkin" class="${fn:contains(uri, 'checkin') ? 'active' : ''}">✅ Soát vé</a>
  <c:if test="${sessionScope.user.role == 'ADMIN'}">
    <a href="${ctx}/admin/dashboard">📊 Trang quản trị</a>
  </c:if>
  <a href="${ctx}/HomeController">🏠 Trang khách hàng</a>
</div>
