<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="${empty lichChieu ? 'Thêm lịch chiếu' : 'Sửa lịch chiếu'} - CineAdmin" scope="request" />
<c:set var="pageHeading" value="${empty lichChieu ? 'Thêm lịch chiếu mới' : 'Sửa lịch chiếu'}" scope="request" />
<c:set var="currentMenu" value="lichchieu" scope="request" />
<jsp:include page="common/header.jsp" />

<div class="panel">
    <c:if test="${not empty loi}">
        <div class="alert alert-error">${loi}</div>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/admin/lichchieu">
        <c:if test="${not empty lichChieu}">
            <input type="hidden" name="id" value="${lichChieu.id}">
        </c:if>

        <div class="form-grid">
            <div class="form-group">
                <label>Phim</label>
                <select name="phimId" required>
                    <option value="">-- Chọn phim --</option>
                    <c:forEach var="p" items="${danhSachPhim}">
                        <option value="${p.id}" ${lichChieu.phimId == p.id ? 'selected' : ''}>${p.tenPhim}</option>
                    </c:forEach>
                </select>
            </div>

            <div class="form-group">
                <label>Phòng chiếu</label>
                <select name="phongId" required>
                    <option value="">-- Chọn phòng --</option>
                    <c:forEach var="ph" items="${danhSachPhong}">
                        <option value="${ph.id}" ${lichChieu.phongId == ph.id ? 'selected' : ''}>${ph.tenPhong}</option>
                    </c:forEach>
                </select>
            </div>

            <div class="form-group">
                <label>Ngày chiếu</label>
                <fmt:formatDate value="${lichChieu.ngayChieu}" pattern="yyyy-MM-dd" var="ngayCC"/>
                <input type="date" name="ngayChieu" value="${ngayCC}" required>
            </div>

            <div class="form-group">
                <label>Giờ chiếu</label>
                <fmt:formatDate value="${lichChieu.gioChieu}" pattern="HH:mm" var="gioCC"/>
                <input type="time" name="gioChieu" value="${gioCC}" required>
            </div>

            <div class="form-group">
                <label>Giá vé (VNĐ)</label>
                <input type="number" name="giaVe" value="${lichChieu.giaVe}" min="0" step="1000" required>
            </div>
        </div>

        <div style="margin-top:20px;">
            <button type="submit" class="btn">Lưu lịch chiếu</button>
            <a href="${pageContext.request.contextPath}/admin/lichchieu" class="btn btn-secondary">Hủy</a>
        </div>
    </form>
</div>

<jsp:include page="common/footer.jsp" />
