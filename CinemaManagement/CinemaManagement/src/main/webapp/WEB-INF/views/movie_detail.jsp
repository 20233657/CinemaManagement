<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="${phim.tenPhim} - CinePlex" scope="request" />
<jsp:include page="common/header.jsp" />

<div class="container">
    <div class="movie-detail">
        <img src="${phim.posterUrl}" alt="${phim.tenPhim}">
        <div class="content">
            <h1>${phim.tenPhim}</h1>
            <p><strong>Thể loại:</strong> ${phim.theLoai}</p>
            <p><strong>Đạo diễn:</strong> ${phim.daoDien}</p>
            <p><strong>Diễn viên:</strong> ${phim.dienVien}</p>
            <p><strong>Thời lượng:</strong> ${phim.thoiLuong} phút</p>
            <p><strong>Khởi chiếu:</strong> <fmt:formatDate value="${phim.ngayKhoiChieu}" pattern="dd/MM/yyyy"/></p>
            <p style="margin-top:14px;">${phim.moTa}</p>
        </div>
    </div>

    <h2 class="section-title">Lịch chiếu</h2>
    <c:if test="${empty danhSachLichChieu}">
        <p>Hiện chưa có lịch chiếu nào cho phim này.</p>
    </c:if>
    <div class="showtime-list">
        <c:forEach var="lc" items="${danhSachLichChieu}">
            <div class="showtime-item">
                <div class="time"><fmt:formatDate value="${lc.gioChieu}" pattern="HH:mm"/></div>
                <div class="room">${lc.tenPhong} • <fmt:formatDate value="${lc.ngayChieu}" pattern="dd/MM/yyyy"/></div>
                <div class="price"><fmt:formatNumber value="${lc.giaVe}" type="number"/>đ</div>
                <a class="btn btn-sm" href="${pageContext.request.contextPath}/datve?lichchieu=${lc.id}">Đặt vé</a>
            </div>
        </c:forEach>
    </div>
</div>

<jsp:include page="common/footer.jsp" />
