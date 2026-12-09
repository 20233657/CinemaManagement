<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Lịch chiếu - Cinema Đông Á</title>
  <link rel="stylesheet" href="${ctx}/assets/css/style.css?v=glass16">
</head>
<body>
<jsp:include page="/views/common/header.jsp" />

<div class="container">
  <div class="page-header">
    <h2 class="section-title" style="margin-bottom:0;">Lịch chiếu Cinema Đông Á</h2>
  </div>

  <%-- Thanh chọn ngày: 7 ngày kể từ hôm nay --%>
  <div class="sch-days">
    <c:forEach var="t" items="${tabs}">
      <c:url var="dayUrl" value="/schedule">
        <c:param name="date" value="${t.iso}" />
        <c:if test="${not empty selCinema}"><c:param name="cinema" value="${selCinema}" /></c:if>
        <c:if test="${not empty selFormat}"><c:param name="format" value="${selFormat}" /></c:if>
      </c:url>
      <a class="sch-day ${t.iso == selDate ? 'active' : ''}" href="${dayUrl}">
        <small>${t.dow}</small><strong>${t.label}</strong>
      </a>
    </c:forEach>
  </div>

  <form class="sch-filter" method="get" action="${ctx}/schedule">
    <input type="hidden" name="date" value="${selDate}">
    <label>Rạp
      <select name="cinema" onchange="this.form.submit()">
        <option value="">Tất cả rạp</option>
        <c:forEach var="ci" items="${cinemas}">
          <option value="${ci.cinemaId}" ${selCinema == ci.cinemaId ? 'selected' : ''}><c:out value="${ci.cinemaName}" /></option>
        </c:forEach>
      </select>
    </label>
    <label>Định dạng
      <select name="format" onchange="this.form.submit()">
        <option value="">Tất cả định dạng</option>
        <c:forEach var="f" items="${formatOptions}">
          <option value="${f}" ${selFormat == f ? 'selected' : ''}>${f}</option>
        </c:forEach>
      </select>
    </label>
    <span class="sch-note">Lịch chiếu <strong>${dateText}</strong><c:if test="${isToday}"> (hôm nay)</c:if> &middot; giờ đã qua được làm mờ.</span>
  </form>

  <c:if test="${empty scheduleMovies}">
    <div class="empty-state">Chưa có suất chiếu nào trong ngày này. Hãy thử chọn ngày hoặc rạp khác.</div>
  </c:if>

  <c:forEach var="m" items="${scheduleMovies}">
    <article class="sch-movie panel">
      <a class="sch-poster" href="${ctx}/movie?id=${m.movieId}"><img src="<c:url value='${m.posterUrl}'/>" alt="<c:out value='${m.title}' />" loading="lazy"></a>
      <div class="sch-body">
        <div class="sch-head">
          <a class="sch-title" href="${ctx}/movie?id=${m.movieId}"><c:out value="${m.title}" /></a>
          <span class="badge age">${m.ageRating}</span>
        </div>
        <div class="sch-meta">${m.duration} phút &middot; <c:out value="${m.genre}" /></div>

        <c:forEach var="fm" items="${m.formats}">
          <div class="sch-row">
            <div class="sch-format"><c:out value="${fm.key}" /></div>
            <div class="sch-times">
              <c:forEach var="s" items="${fm.value}">
                <c:choose>
                  <c:when test="${s.past}">
                    <span class="sch-chip disabled" title="Suất đã bắt đầu">${s.startText}</span>
                  </c:when>
                  <c:otherwise>
                    <a class="sch-chip" href="${ctx}/booking/seats?showtimeId=${s.showtimeId}"
                       title="<c:out value='${s.roomName}' /> · kết thúc ${s.endText} · từ <fmt:formatNumber value='${s.basePrice}' type='number' /> đ">${s.startText}</a>
                  </c:otherwise>
                </c:choose>
              </c:forEach>
            </div>
          </div>
        </c:forEach>
      </div>
    </article>
  </c:forEach>
</div>

<jsp:include page="/views/common/footer.jsp" />
</body>
</html>
