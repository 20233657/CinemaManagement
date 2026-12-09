<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Thêm suất chiếu - Admin</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css?v=glass10">
</head>
<body>
<jsp:include page="/views/common/header.jsp" />

<div class="admin-wrapper">
  <jsp:include page="/views/common/admin_sidebar.jsp" />

  <div class="admin-content">
    <h2 class="section-title">Thêm suất chiếu lẻ</h2>

    <div class="form-card" style="max-width:520px;margin:0;">
      <form method="post" action="${pageContext.request.contextPath}/admin/showtimes">
        <div class="form-group">
          <label>Phim</label>
          <select name="movieId" required>
            <c:forEach var="m" items="${movies}">
              <option value="${m.movieId}">${m.title} (${m.status == 'SHOWING' ? 'đang chiếu' : 'sắp chiếu'}, ${m.duration} phút)</option>
            </c:forEach>
          </select>
        </div>
        <div class="form-group">
          <label>Phòng chiếu</label>
          <select name="roomId" required>
            <c:forEach var="r" items="${rooms}">
              <option value="${r.roomId}">${r.cinemaName} - ${r.roomName} (${r.roomType})</option>
            </c:forEach>
          </select>
        </div>
        <div class="form-group">
          <label>Ngày chiếu</label>
          <input type="date" name="showDate" required min="${today}">
        </div>
        <div style="display:flex;gap:14px;">
          <div class="form-group" style="flex:1;">
            <label>Giờ bắt đầu</label>
            <input type="time" name="startTime" required>
          </div>
          <div class="form-group" style="flex:1;">
            <label>Giờ kết thúc (để trống = tự tính theo thời lượng phim)</label>
            <input type="time" name="endTime">
          </div>
        </div>
        <div class="form-group">
          <label>Giá vé (đ)</label>
          <input type="number" name="basePrice" value="75000" required min="0" step="1000">
        </div>
        <div class="form-actions">
          <button type="submit" class="btn-red">Lưu suất chiếu</button>
        </div>
      </form>
    </div>
  </div>
</div>

<jsp:include page="/views/common/footer.jsp" />
</body>
</html>
