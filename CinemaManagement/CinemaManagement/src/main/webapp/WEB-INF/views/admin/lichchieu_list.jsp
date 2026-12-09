<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Lịch chiếu - CineAdmin" scope="request" />
<c:set var="pageHeading" value="Quản lý lịch chiếu" scope="request" />
<c:set var="currentMenu" value="lichchieu" scope="request" />
<jsp:include page="common/header.jsp" />

<div class="panel">
    <div class="panel-header">
        <h2>Danh sách lịch chiếu</h2>
        <a href="${pageContext.request.contextPath}/admin/lichchieu?action=new" class="btn">+ Thêm lịch chiếu</a>
    </div>

    <table>
        <thead>
        <tr>
            <th>Phim</th>
            <th>Phòng</th>
            <th>Ngày chiếu</th>
            <th>Giờ chiếu</th>
            <th>Giá vé</th>
            <th>Hành động</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="lc" items="${danhSachLichChieu}">
            <tr>
                <td>${lc.tenPhim}</td>
                <td>${lc.tenPhong}</td>
                <td><fmt:formatDate value="${lc.ngayChieu}" pattern="dd/MM/yyyy"/></td>
                <td><fmt:formatDate value="${lc.gioChieu}" pattern="HH:mm"/></td>
                <td><fmt:formatNumber value="${lc.giaVe}" type="number"/>đ</td>
                <td>
                    <a href="${pageContext.request.contextPath}/admin/lichchieu?action=edit&id=${lc.id}" class="btn btn-sm btn-edit">Sửa</a>
                    <a href="${pageContext.request.contextPath}/admin/lichchieu?action=delete&id=${lc.id}" class="btn btn-sm btn-delete"
                       onclick="return confirm('Xóa lịch chiếu này sẽ xóa toàn bộ vé liên quan. Tiếp tục?');">Xóa</a>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty danhSachLichChieu}">
            <tr><td colspan="6" style="text-align:center;color:#999;">Chưa có lịch chiếu nào.</td></tr>
        </c:if>
        </tbody>
    </table>
</div>

<jsp:include page="common/footer.jsp" />
