<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Trang chủ - CinePlex" scope="request" />
<jsp:include page="common/header.jsp" />

<div class="container">
    <h2 class="section-title">🎬 Phim đang chiếu</h2>
    <div class="movie-grid">
        <c:forEach var="phim" items="${dangChieu}">
            <a href="${pageContext.request.contextPath}/phim?id=${phim.id}" class="movie-card">
                <img src="${phim.posterUrl}" alt="${phim.tenPhim}">
                <div class="info">
                    <h3>${phim.tenPhim}</h3>
                    <p>${phim.theLoai} • ${phim.thoiLuong} phút</p>
                    <span class="badge">Đang chiếu</span>
                </div>
            </a>
        </c:forEach>
        <c:if test="${empty dangChieu}">
            <p>Hiện chưa có phim đang chiếu.</p>
        </c:if>
    </div>

    <h2 class="section-title">🍿 Phim sắp chiếu</h2>
    <div class="movie-grid">
        <c:forEach var="phim" items="${sapChieu}">
            <a href="${pageContext.request.contextPath}/phim?id=${phim.id}" class="movie-card">
                <img src="${phim.posterUrl}" alt="${phim.tenPhim}">
                <div class="info">
                    <h3>${phim.tenPhim}</h3>
                    <p>${phim.theLoai} • ${phim.thoiLuong} phút</p>
                    <span class="badge" style="background:#b8720a;">Sắp chiếu</span>
                </div>
            </a>
        </c:forEach>
        <c:if test="${empty sapChieu}">
            <p>Hiện chưa có phim sắp chiếu.</p>
        </c:if>
    </div>
</div>

<jsp:include page="common/footer.jsp" />
