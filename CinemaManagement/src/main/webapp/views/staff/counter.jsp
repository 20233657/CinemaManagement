<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Quầy bán vé - Cinema</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css?v=glass10">
</head>
<body>
<jsp:include page="/views/common/header.jsp" />

<div class="admin-wrapper">
  <jsp:include page="/views/common/staff_sidebar.jsp" />

  <div class="admin-content">
    <div class="page-header"><h2 class="section-title" style="margin:0;">Bán vé tại quầy - chọn suất chiếu</h2></div>

    <c:forEach var="entry" items="${showtimesByDate}">
      <fmt:parseDate value="${entry.key}" pattern="yyyy-MM-dd" var="d" />
      <h3 class="section-title" style="font-size:16px;margin-top:24px;">Ngày <fmt:formatDate value="${d}" pattern="dd/MM/yyyy" /></h3>
      <table class="data-table">
        <thead>
          <tr><th>Phim</th><th>Phòng</th><th>Giờ chiếu</th><th>Giá vé</th><th></th></tr>
        </thead>
        <tbody>
          <c:forEach var="s" items="${entry.value}">
            <tr>
              <td><b><c:out value="${s.movieTitle}" /></b></td>
              <td><c:out value="${s.roomName}" /> (${s.roomType})</td>
              <td>${s.startTime} - ${s.endTime}</td>
              <td><fmt:formatNumber value="${s.basePrice}" type="number" /> đ</td>
              <td><a class="btn-red" style="padding:6px 14px;font-size:13px;"
                     href="${pageContext.request.contextPath}/staff/seats?showtimeId=${s.showtimeId}">Chọn ghế</a></td>
            </tr>
          </c:forEach>
        </tbody>
      </table>
    </c:forEach>

    <c:if test="${empty showtimesByDate}">
      <div class="empty-state">Hiện không có suất chiếu nào còn bán. Vào trang quản trị &rarr; Suất chiếu để thêm lịch chiếu.</div>
    </c:if>
  </div>
</div>

<jsp:include page="/views/common/footer.jsp" />
</body>
</html>
