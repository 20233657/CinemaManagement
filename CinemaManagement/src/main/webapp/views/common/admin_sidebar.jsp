<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="uri" value="${pageContext.request.requestURI}" />
<div class="admin-sidebar">
  <a href="${ctx}/admin/dashboard" class="${fn:contains(uri, 'dashboard') ? 'active' : ''}">📊 Tổng quan</a>
  <a href="${ctx}/admin/movies" class="${fn:contains(uri, 'movies') ? 'active' : ''}">🎬 Quản lý phim</a>
  <a href="${ctx}/admin/showtimes" class="${fn:contains(uri, 'showtimes') ? 'active' : ''}">🕑 Suất chiếu</a>
  <a href="${ctx}/admin/bookings" class="${fn:contains(uri, 'bookings') ? 'active' : ''}">🎟️ Đơn đặt vé</a>
  <a href="${ctx}/admin/products" class="${fn:contains(uri, 'products') ? 'active' : ''}">🍿 Bắp nước &amp; quà</a>
  <a href="${ctx}/admin/customers" class="${fn:contains(uri, 'customers') ? 'active' : ''}">👤 Khách hàng</a>
  <a href="${ctx}/HomeController">🏠 Về trang chủ</a>
</div>
