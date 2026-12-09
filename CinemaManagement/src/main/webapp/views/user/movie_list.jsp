<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Danh sách phim - Cinema Đông Á</title>
  <link rel="stylesheet" href="${ctx}/assets/css/style.css?v=glass10">
</head>
<body>
<jsp:include page="/views/common/header.jsp" />

<div class="container">
  <div class="page-header">
    <h2 class="section-title" style="margin-bottom:0;">Danh sách phim</h2>
    <form method="get" action="${ctx}/movies">
      <input type="text" name="keyword" placeholder="Tìm phim..." value="<c:out value='${keyword}'/>"
             style="width:240px;">
    </form>
  </div>

  <div class="tab-bar">
    <a href="${ctx}/movies" class="${empty status ? 'active' : ''}">Tất cả</a>
    <a href="${ctx}/movies?status=SHOWING" class="${status == 'SHOWING' ? 'active' : ''}">Đang chiếu</a>
    <a href="${ctx}/movies?status=COMING_SOON" class="${status == 'COMING_SOON' ? 'active' : ''}">Sắp chiếu</a>
  </div>

  <div class="movie-grid">
    <c:forEach var="m" items="${movies}">
      <a class="movie-card" href="${ctx}/movie?id=${m.movieId}">
        <c:if test="${m.featured}"><span class="hot-tag">HOT</span></c:if>
        <img src="<c:url value='${m.posterUrl}'/>" alt="<c:out value='${m.title}' />">
        <div class="info">
          <span class="badge age">${m.ageRating}</span>
          <div class="title"><c:out value="${m.title}" /></div>
          <div class="meta"><c:out value="${m.genre}" /> &middot; ${m.duration} phút</div>
        </div>
      </a>
    </c:forEach>
    <c:if test="${empty movies}">
      <div class="empty-state">Không tìm thấy phim phù hợp.</div>
    </c:if>
  </div>
</div>

<jsp:include page="/views/common/footer.jsp" />
</body>
</html>
