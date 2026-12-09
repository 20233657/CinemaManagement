<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title><c:out value="${movie.title}" /> - Cinema Đông Á</title>
  <link rel="stylesheet" href="${ctx}/assets/css/style.css?v=glass10">
</head>
<body>
<jsp:include page="/views/common/header.jsp" />

<section class="movie-detail-hero">
  <div class="detail-backdrop" style="background-image:url('<c:url value='${movie.posterUrl}'/>');"></div>
  <div class="movie-detail-inner">
    <img src="<c:url value='${movie.posterUrl}'/>" alt="<c:out value='${movie.title}' />">
    <div class="movie-detail-info">
      <span class="hot-badge">${movie.status == 'SHOWING' ? 'Đang chiếu' : 'Sắp chiếu'}</span>
      <h1><c:out value="${movie.title}" /></h1>
      <div class="detail-pills">
        <span>${movie.duration} phút</span>
        <span><c:out value="${movie.genre}" /></span>
        <span>${movie.ageRating}</span>
      </div>
      <div class="meta-row">Đạo diễn: <c:out value="${movie.director}" /></div>
      <div class="meta-row">Diễn viên: <c:out value="${movie.actors}" /></div>
      <div class="meta-row">Khởi chiếu: ${movie.releaseDate}</div>
      <p class="desc"><c:out value="${movie.description}" /></p>
      <a class="btn-red detail-cta" href="#showtimes">Chọn suất chiếu</a>
    </div>
  </div>
</section>

<div class="container" id="showtimes">
  <h2 class="section-title">Lịch chiếu</h2>

  <c:if test="${empty groupedByDate}">
    <div class="empty-state">Hiện chưa có suất chiếu nào cho phim này.</div>
  </c:if>

  <c:if test="${not empty groupedByDate}">
    <div class="date-tabs">
      <c:forEach var="entry" items="${groupedByDate}" varStatus="st">
        <div class="date-tab ${st.first ? 'active' : ''}" onclick="showDate('${entry.key}', this)">${entry.key}</div>
      </c:forEach>
    </div>

    <c:forEach var="entry" items="${groupedByDate}" varStatus="st">
      <div class="showtime-group ${st.first ? 'active' : ''}" id="date-${entry.key}">
        <%-- Lấy danh sách tên phòng không trùng lặp bằng Set (đưa vào request ở servlet sẽ gọn hơn,
             nhưng để đơn giản ta duyệt trực tiếp và bỏ qua phòng đã hiển thị bằng biến cờ) --%>
        <c:forEach var="roomName" items="${entry.value}" varStatus="rs">
          <c:set var="isNewRoom" value="true" />
          <c:if test="${rs.index > 0}">
            <c:forEach var="prev" items="${entry.value}" end="${rs.index - 1}">
              <c:if test="${prev.roomName == roomName.roomName}"><c:set var="isNewRoom" value="false" /></c:if>
            </c:forEach>
          </c:if>
          <c:if test="${isNewRoom}">
            <div class="room-block">
              <h4><c:out value="${roomName.roomName}" /> (${roomName.roomType})</h4>
              <div class="showtime-list">
                <c:forEach var="s2" items="${entry.value}">
                  <c:if test="${s2.roomName == roomName.roomName}">
                    <a class="showtime-btn" href="${ctx}/booking/seats?showtimeId=${s2.showtimeId}">
                      ${s2.startTime}
                    </a>
                  </c:if>
                </c:forEach>
              </div>
            </div>
          </c:if>
        </c:forEach>
      </div>
    </c:forEach>
  </c:if>
</div>

<jsp:include page="/views/common/footer.jsp" />

<script>
function showDate(date, el) {
  document.querySelectorAll('.date-tab').forEach(t => t.classList.remove('active'));
  document.querySelectorAll('.showtime-group').forEach(g => g.classList.remove('active'));
  el.classList.add('active');
  document.getElementById('date-' + date).classList.add('active');
}
</script>
</body>
</html>
