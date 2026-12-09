<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Quản lý phim - Admin</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css?v=glass10">
</head>
<body>
<jsp:include page="/views/common/header.jsp" />

<div class="admin-wrapper">
  <jsp:include page="/views/common/admin_sidebar.jsp" />

  <div class="admin-content">
    <div class="page-header">
      <h2 class="section-title" style="margin:0;">Quản lý phim</h2>
      <a class="btn-red" href="${pageContext.request.contextPath}/admin/movies?action=new">+ Thêm phim mới</a>
    </div>

    <jsp:include page="/views/common/flash.jsp" />

    <div style="display:flex;gap:8px;flex-wrap:wrap;margin:0 0 14px;">
      <a class="btn-outline ${fStatus == '' ? 'active' : ''}" style="padding:6px 14px;font-size:13px;" href="${pageContext.request.contextPath}/admin/movies">Tất cả</a>
      <a class="btn-outline" style="padding:6px 14px;font-size:13px;" href="${pageContext.request.contextPath}/admin/movies?status=SHOWING">Đang chiếu</a>
      <a class="btn-outline" style="padding:6px 14px;font-size:13px;" href="${pageContext.request.contextPath}/admin/movies?status=COMING_SOON">Sắp chiếu</a>
      <a class="btn-outline" style="padding:6px 14px;font-size:13px;" href="${pageContext.request.contextPath}/admin/movies?status=ENDED">Ngừng chiếu</a>
    </div>
    <p style="font-size:12.5px;color:#888;margin:0 0 12px;">Phim "Sắp chiếu" sẽ tự chuyển sang "Đang chiếu" khi tới ngày khởi chiếu.</p>

    <table class="data-table">
      <thead>
        <tr><th>Poster</th><th>Tên phim</th><th>Thể loại</th><th>Thời lượng</th><th>Suất sắp tới</th><th>Ngày lên phim và trạng thái</th><th>Thao tác</th></tr>
      </thead>
      <tbody>
        <c:forEach var="m" items="${movies}">
          <tr>
            <td><img src="<c:url value='${m.posterUrl}'/>" style="width:50px;height:70px;object-fit:cover;border-radius:4px;"></td>
            <td>${m.title}<c:if test="${m.featured}"> <span class="hot-tag-inline">🔥 Hot</span></c:if></td>
            <td>${m.genre}</td>
            <td>${m.duration} phút</td>
            <td>
              <c:set var="n" value="${upcoming[m.movieId]}"/>
              <c:choose>
                <c:when test="${empty n}"><span style="color:var(--danger);">0</span></c:when>
                <c:otherwise>${n}</c:otherwise>
              </c:choose>
              <a href="${pageContext.request.contextPath}/admin/showtimes?movieId=${m.movieId}" style="font-size:12px;"> xem</a>
            </td>
            <td>
              <form method="post" action="${pageContext.request.contextPath}/admin/movies" style="display:flex;gap:6px;align-items:center;flex-wrap:wrap;">
                <input type="hidden" name="action" value="schedule">
                <input type="hidden" name="movieId" value="${m.movieId}">
                <input type="hidden" name="back" value="${fStatus}">
                <input type="date" name="releaseDate" value="${m.releaseDate}" style="padding:5px 8px;font-size:12.5px;">
                <select name="status" style="padding:5px 8px;font-size:12.5px;">
                  <option value="SHOWING" ${m.status == 'SHOWING' ? 'selected' : ''}>Đang chiếu</option>
                  <option value="COMING_SOON" ${m.status == 'COMING_SOON' ? 'selected' : ''}>Sắp chiếu</option>
                  <option value="ENDED" ${m.status == 'ENDED' ? 'selected' : ''}>Ngừng chiếu</option>
                </select>
                <button type="submit" class="btn-outline" style="padding:5px 12px;font-size:12px;">Lưu</button>
              </form>
            </td>
            <td>
              <a href="${pageContext.request.contextPath}/admin/movies?action=edit&id=${m.movieId}" class="btn-outline" style="padding:5px 12px;font-size:12px;">Sửa</a>
              <a href="${pageContext.request.contextPath}/admin/movies?action=delete&id=${m.movieId}"
                 class="btn-outline" style="padding:5px 12px;font-size:12px;color:var(--danger);border-color:rgba(255,122,110,.55);"
                 onclick="return confirm('Xóa phim này? Các suất chiếu liên quan cũng sẽ bị xóa.');">Xóa</a>
            </td>
          </tr>
        </c:forEach>
        <c:if test="${empty movies}">
          <tr><td colspan="7" class="empty-state">Không có phim nào.</td></tr>
        </c:if>
      </tbody>
    </table>
  </div>
</div>

<jsp:include page="/views/common/footer.jsp" />
</body>
</html>
