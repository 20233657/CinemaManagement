<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="hdrUri" value="${pageContext.request.requestURI}" />
<header class="main-header">
  <div class="header-inner">
    <a class="logo" href="${ctx}/HomeController">
      <svg width="38" height="38" viewBox="0 0 40 40" aria-hidden="true"><defs><linearGradient id="lgLogo" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#ffd36b"/><stop offset="1" stop-color="#ff8a2e"/></linearGradient></defs><rect x="1" y="1" width="38" height="38" rx="12" fill="url(#lgLogo)"/><rect x="1.5" y="1.5" width="37" height="37" rx="11.5" fill="none" stroke="#fff" stroke-opacity=".55"/><path d="M15 11.5v17a1 1 0 0 0 1.5.86l14-8.5a1 1 0 0 0 0-1.72l-14-8.5A1 1 0 0 0 15 11.5z" fill="#fff"/></svg>
      <div>CINEMA<span>DA</span></div>
    </a>
    <nav class="nav-menu">
      <a href="${ctx}/HomeController" class="${fn:contains(hdrUri, 'user/home') ? 'active' : ''}">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true"><path d="M12 3 2 12h3v8h5v-5h4v5h5v-8h3z"/></svg>Trang chủ</a>
      <a href="${ctx}/movies?status=SHOWING" class="${fn:contains(hdrUri, 'movie_list') and param.status == 'SHOWING' ? 'active' : ''}">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true"><path d="M4 5h16a1 1 0 0 1 1 1v12a1 1 0 0 1-1 1H4a1 1 0 0 1-1-1V6a1 1 0 0 1 1-1zm2 2v2h2V7zm0 4v2h2v-2zm0 4v2h2v-2zm10-8v2h2V7zm0 4v2h2v-2zm0 4v2h2v-2zM10 8v8l5-4z"/></svg>Phim đang chiếu</a>
      <a href="${ctx}/movies?status=COMING_SOON" class="${fn:contains(hdrUri, 'movie_list') and param.status == 'COMING_SOON' ? 'active' : ''}">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true"><path d="M7 2v2H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6a2 2 0 0 0-2-2h-2V2h-2v2H9V2zm-2 8h14v10H5z"/></svg>Phim sắp chiếu</a>
      <a href="${ctx}/schedule" class="${fn:contains(hdrUri, 'user/schedule') ? 'active' : ''}">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true"><path d="M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20zm0 2a8 8 0 1 1 0 16 8 8 0 0 1 0-16zm-1 3v6l5 3 1-1.7-4-2.3V7z"/></svg>Lịch chiếu</a>
      <c:if test="${not empty sessionScope.user and sessionScope.user.role != 'STAFF'}">
        <a href="${ctx}/account/tickets" class="${fn:contains(hdrUri, 'my_tickets') ? 'active' : ''}">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true"><path d="M3 7a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2v3a2 2 0 0 0 0 4v3a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-3a2 2 0 0 0 0-4z"/></svg>Vé của tôi</a>
      </c:if>
    </nav>
    <div>
      <c:choose>
        <c:when test="${not empty sessionScope.user}">
          <div class="user-chip">
            <div class="avatar">${fn:substring(sessionScope.user.fullName, 0, 1)}</div>
            <span><c:out value="${sessionScope.user.fullName}" /></span>
            <c:if test="${sessionScope.user.role == 'ADMIN'}">
              <a class="btn-outline" href="${ctx}/admin/dashboard">Quản trị</a>
            </c:if>
            <c:if test="${sessionScope.user.role == 'STAFF' or sessionScope.user.role == 'ADMIN'}">
              <a class="btn-outline" href="${ctx}/staff/counter">Quầy bán vé</a>
            </c:if>
            <a class="btn-outline" href="${ctx}/account/password">Đổi mật khẩu</a>
            <a class="btn-outline" href="${ctx}/logout">Đăng xuất</a>
          </div>
        </c:when>
        <c:otherwise>
          <a class="btn-red" href="${ctx}/login">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true"><path d="M12 12a5 5 0 1 0 0-10 5 5 0 0 0 0 10zm0 2c-4.4 0-8 2.2-8 5v1h16v-1c0-2.8-3.6-5-8-5z"/></svg>Đăng nhập</a>
        </c:otherwise>
      </c:choose>
    </div>
  </div>
</header>
<c:if test="${not empty sessionScope.flashSuccess}">
  <div class="alert alert-success alert-flash" style="margin-top:14px;"><c:out value="${sessionScope.flashSuccess}" /></div>
  <c:remove var="flashSuccess" scope="session" />
</c:if>
