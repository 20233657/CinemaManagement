<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Tổng quan - CineAdmin" scope="request" />
<c:set var="pageHeading" value="Tổng quan hệ thống" scope="request" />
<c:set var="currentMenu" value="dashboard" scope="request" />
<jsp:include page="common/header.jsp" />

<div class="cards">
    <div class="stat-card">
        <div class="label">Tổng số phim</div>
        <div class="value">${tongSoPhim}</div>
    </div>
    <div class="stat-card">
        <div class="label">Tổng số lịch chiếu</div>
        <div class="value">${tongSoLichChieu}</div>
    </div>
    <div class="stat-card accent">
        <div class="label">Tổng số vé đã bán</div>
        <div class="value">${tongSoVe}</div>
    </div>
    <div class="stat-card accent">
        <div class="label">Doanh thu</div>
        <div class="value"><fmt:formatNumber value="${tongDoanhThu}" type="number"/>đ</div>
    </div>
</div>

<div class="panel">
    <div class="panel-header">
        <h2>Thao tác nhanh</h2>
    </div>
    <a href="${pageContext.request.contextPath}/admin/phim?action=new" class="btn">+ Thêm phim mới</a>
    &nbsp;
    <a href="${pageContext.request.contextPath}/admin/lichchieu?action=new" class="btn btn-secondary">+ Thêm lịch chiếu</a>
    &nbsp;
    <a href="${pageContext.request.contextPath}/admin/ve?action=new" class="btn btn-secondary">+ Thêm vé thủ công</a>
</div>

<jsp:include page="common/footer.jsp" />
