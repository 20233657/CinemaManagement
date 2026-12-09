<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Lập lịch chiếu hàng loạt - Admin</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css?v=glass10">
  <style>
    .chip-row { display:flex; flex-wrap:wrap; gap:8px; }
    .chip-row label { display:inline-flex; align-items:center; gap:6px; padding:7px 14px; margin:0;
      border:1px solid rgba(255,255,255,.22); border-radius:999px; font-size:13px; font-weight:600; cursor:pointer;
      background:rgba(255,255,255,.08); color:var(--text); backdrop-filter:blur(10px); }
    .chip-row label:has(input:checked) { background:linear-gradient(135deg,var(--accent),var(--accent-2)); border-color:transparent; color:#fff; }
    .chip-row input { width:auto; margin:0; accent-color:#ff4a38; }
    .hint { font-size:12px; color:var(--muted); margin-top:6px; }
  </style>
</head>
<body>
<jsp:include page="/views/common/header.jsp" />

<div class="admin-wrapper">
  <jsp:include page="/views/common/admin_sidebar.jsp" />

  <div class="admin-content">
    <h2 class="section-title">Lập lịch chiếu hàng loạt</h2>
    <jsp:include page="/views/common/flash.jsp" />

    <div class="form-card" style="max-width:720px;margin:0;">
      <form method="post" action="${pageContext.request.contextPath}/admin/showtimes">
        <input type="hidden" name="action" value="bulk">

        <div class="form-group">
          <label>Phim</label>
          <select name="movieId" required>
            <c:forEach var="m" items="${movies}">
              <option value="${m.movieId}">${m.title} (${m.status == 'SHOWING' ? 'đang chiếu' : 'sắp chiếu'}, ${m.duration} phút)</option>
            </c:forEach>
          </select>
          <div class="hint">Giờ kết thúc tự tính theo thời lượng phim; các suất trùng giờ phòng (cách nhau dưới 15 phút) sẽ được bỏ qua.</div>
        </div>

        <div class="form-group">
          <label>Phòng chiếu</label>
          <div class="chip-row">
            <c:forEach var="r" items="${rooms}">
              <label><input type="checkbox" name="roomIds" value="${r.roomId}" ${r.roomId == rooms[0].roomId ? 'checked' : ''}> ${r.roomName} (${r.roomType})</label>
            </c:forEach>
          </div>
        </div>

        <div style="display:flex;gap:14px;">
          <div class="form-group" style="flex:1;"><label>Từ ngày</label><input type="date" name="dateFrom" value="${today}" min="${today}" required></div>
          <div class="form-group" style="flex:1;"><label>Đến ngày</label><input type="date" name="dateTo" value="${today.plusDays(6)}" min="${today}" required></div>
        </div>

        <div class="form-group">
          <label>Các ngày trong tuần</label>
          <div class="chip-row">
            <label><input type="checkbox" name="dow" value="1" checked> Thứ 2</label>
            <label><input type="checkbox" name="dow" value="2" checked> Thứ 3</label>
            <label><input type="checkbox" name="dow" value="3" checked> Thứ 4</label>
            <label><input type="checkbox" name="dow" value="4" checked> Thứ 5</label>
            <label><input type="checkbox" name="dow" value="5" checked> Thứ 6</label>
            <label><input type="checkbox" name="dow" value="6" checked> Thứ 7</label>
            <label><input type="checkbox" name="dow" value="7" checked> Chủ nhật</label>
          </div>
        </div>

        <div class="form-group">
          <label>Khung giờ chiếu</label>
          <div class="chip-row">
            <label><input type="checkbox" name="times" value="09:00"> 09:00</label>
            <label><input type="checkbox" name="times" value="10:00" checked> 10:00</label>
            <label><input type="checkbox" name="times" value="12:30"> 12:30</label>
            <label><input type="checkbox" name="times" value="15:00" checked> 15:00</label>
            <label><input type="checkbox" name="times" value="17:30"> 17:30</label>
            <label><input type="checkbox" name="times" value="20:00" checked> 20:00</label>
            <label><input type="checkbox" name="times" value="22:00"> 22:00</label>
          </div>
          <input type="text" name="customTimes" placeholder="Giờ khác, cách nhau bằng dấu phẩy. Ví dụ: 13:45, 21:15" style="margin-top:8px;">
        </div>

        <div class="form-group">
          <label>Giá vé cơ bản (đ)</label>
          <input type="number" name="basePrice" value="75000" required min="0" step="1000">
        </div>

        <div class="form-actions">
          <button type="submit" class="btn-red">Tạo lịch chiếu</button>
          <a class="btn-outline" href="${pageContext.request.contextPath}/admin/showtimes">Hủy</a>
        </div>
      </form>
    </div>
  </div>
</div>

<jsp:include page="/views/common/footer.jsp" />
</body>
</html>
