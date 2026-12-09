<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Quản lý suất chiếu - Admin</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css?v=glass10">
</head>
<body>
<jsp:include page="/views/common/header.jsp" />

<div class="admin-wrapper">
  <jsp:include page="/views/common/admin_sidebar.jsp" />

  <div class="admin-content">
    <div class="page-header">
      <h2 class="section-title" style="margin:0;">Quản lý suất chiếu</h2>
      <div style="display:flex;gap:10px;flex-wrap:wrap;">
        <a class="btn-red" href="${pageContext.request.contextPath}/admin/showtimes?action=bulk">+ Lập lịch hàng loạt</a>
        <a class="btn-outline" href="${pageContext.request.contextPath}/admin/showtimes?action=new">+ Thêm suất lẻ</a>
      </div>
    </div>

    <jsp:include page="/views/common/flash.jsp" />

    <form method="get" action="${pageContext.request.contextPath}/admin/showtimes" class="filter-bar"
          style="display:flex;gap:12px;align-items:flex-end;flex-wrap:wrap;margin:0 0 16px;">
      <div class="form-group" style="margin:0;">
        <label>Phim</label>
        <select name="movieId">
          <option value="">Tất cả phim</option>
          <c:forEach var="m" items="${movies}">
            <option value="${m.movieId}" ${fMovieId == m.movieId ? 'selected' : ''}>${m.title}</option>
          </c:forEach>
        </select>
      </div>
      <div class="form-group" style="margin:0;"><label>Từ ngày</label><input type="date" name="from" value="${fFrom}"></div>
      <div class="form-group" style="margin:0;"><label>Đến ngày</label><input type="date" name="to" value="${fTo}"></div>
      <label style="display:flex;gap:6px;align-items:center;font-size:13px;margin-bottom:10px;">
        <input type="checkbox" name="past" value="1" ${fPast ? 'checked' : ''}> Hiện cả suất đã qua
      </label>
      <button class="btn-red" type="submit" style="padding:9px 18px;">Lọc</button>
      <a class="btn-outline" href="${pageContext.request.contextPath}/admin/showtimes?action=cleanup"
         onclick="return confirm('Xóa tất cả suất đã chiếu xong và chưa có đơn đặt vé?');"
         style="padding:9px 14px;font-size:13px;">Dọn suất cũ</a>
    </form>

    <table class="data-table">
      <thead>
        <tr><th>Phim</th><th>Phòng</th><th>Ngày chiếu</th><th>Giờ chiếu</th><th>Giá vé</th><th>Đơn vé</th><th>Thao tác</th></tr>
      </thead>
      <tbody>
        <c:forEach var="s" items="${showtimes}">
          <tr style="${s.past ? 'opacity:.55;' : ''}">
            <td>${s.movieTitle}</td>
            <td>${s.roomName} (${s.roomType})</td>
            <td>${s.showDate}</td>
            <td>${s.startTime} - ${s.endTime}<c:if test="${s.past}"> <small>(đã qua)</small></c:if></td>
            <td><fmt:formatNumber value="${s.basePrice}" type="number"/> đ</td>
            <td>${s.bookingCount}</td>
            <td>
              <c:choose>
                <c:when test="${s.bookingCount > 0}"><small>Đã có đơn</small></c:when>
                <c:otherwise>
                  <a href="${pageContext.request.contextPath}/admin/showtimes?action=delete&id=${s.showtimeId}"
                     class="btn-outline" style="padding:5px 12px;font-size:12px;color:var(--danger);border-color:rgba(255,122,110,.55);"
                     onclick="return confirm('Xóa suất chiếu này?');">Xóa</a>
                </c:otherwise>
              </c:choose>
            </td>
          </tr>
        </c:forEach>
        <c:if test="${empty showtimes}">
          <tr><td colspan="7" class="empty-state">Không có suất chiếu nào. Bấm "Lập lịch hàng loạt" để tạo lịch cho tuần tới.</td></tr>
        </c:if>
      </tbody>
    </table>
  </div>
</div>

<jsp:include page="/views/common/footer.jsp" />
</body>
</html>
