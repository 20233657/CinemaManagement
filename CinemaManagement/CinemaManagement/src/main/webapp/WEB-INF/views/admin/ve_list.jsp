<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Quản lý vé - CineAdmin" scope="request" />
<c:set var="pageHeading" value="Quản lý vé" scope="request" />
<c:set var="currentMenu" value="ve" scope="request" />
<jsp:include page="common/header.jsp" />

<div class="panel">
    <div class="panel-header">
        <h2>Danh sách vé (${danhSachVe.size()})</h2>
        <a href="${pageContext.request.contextPath}/admin/ve?action=new" class="btn">+ Thêm vé thủ công</a>
    </div>

    <form method="get" action="${pageContext.request.contextPath}/admin/ve" class="search-box" style="margin-bottom:18px;">
        <input type="text" name="keyword" placeholder="Tìm theo tên khách, SĐT hoặc tên phim..." value="${keyword}">
        <button type="submit" class="btn btn-sm">Tìm kiếm</button>
        <c:if test="${not empty keyword}">
            <a href="${pageContext.request.contextPath}/admin/ve" class="btn btn-sm btn-secondary">Xóa lọc</a>
        </c:if>
    </form>

    <table>
        <thead>
        <tr>
            <th>Mã vé</th>
            <th>Khách hàng</th>
            <th>SĐT</th>
            <th>Phim</th>
            <th>Suất chiếu</th>
            <th>Ghế</th>
            <th>Giá vé</th>
            <th>Trạng thái</th>
            <th>Hành động</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="ve" items="${danhSachVe}">
            <tr>
                <td>#${ve.id}</td>
                <td>${ve.tenKhach}</td>
                <td>${ve.sdtKhach}</td>
                <td>${ve.tenPhim}</td>
                <td>
                    <fmt:formatDate value="${ve.gioChieu}" pattern="HH:mm"/> -
                    <fmt:formatDate value="${ve.ngayChieu}" pattern="dd/MM/yyyy"/><br>
                    <small style="color:#999;">${ve.tenPhong}</small>
                </td>
                <td><strong>${ve.maGhe}</strong></td>
                <td><fmt:formatNumber value="${ve.giaVe}" type="number"/>đ</td>
                <td>
                    <span class="status-tag status-${fn:toLowerCase(ve.trangThai)}">
                        <c:choose>
                            <c:when test="${ve.trangThai == 'DA_DAT'}">Đã đặt</c:when>
                            <c:when test="${ve.trangThai == 'DA_THANH_TOAN'}">Đã thanh toán</c:when>
                            <c:otherwise>Đã hủy</c:otherwise>
                        </c:choose>
                    </span>
                </td>
                <td>
                    <a href="${pageContext.request.contextPath}/admin/ve?action=edit&id=${ve.id}" class="btn btn-sm btn-edit">Sửa</a>
                    <a href="${pageContext.request.contextPath}/admin/ve?action=delete&id=${ve.id}" class="btn btn-sm btn-delete"
                       onclick="return confirm('Bạn có chắc muốn xóa vé này?');">Xóa</a>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty danhSachVe}">
            <tr><td colspan="9" style="text-align:center;color:#999;">Không tìm thấy vé nào.</td></tr>
        </c:if>
        </tbody>
    </table>
</div>

<jsp:include page="common/footer.jsp" />
