<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Phòng chiếu - CineAdmin" scope="request" />
<c:set var="pageHeading" value="Quản lý phòng chiếu" scope="request" />
<c:set var="currentMenu" value="phong" scope="request" />
<jsp:include page="common/header.jsp" />

<div class="panel">
    <div class="panel-header">
        <h2>Danh sách phòng chiếu</h2>
        <a href="${pageContext.request.contextPath}/admin/phong?action=new" class="btn">+ Thêm phòng mới</a>
    </div>

    <table>
        <thead>
        <tr>
            <th>Tên phòng</th>
            <th>Số hàng</th>
            <th>Số cột</th>
            <th>Tổng số ghế</th>
            <th>Hành động</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="phong" items="${danhSachPhong}">
            <tr>
                <td>${phong.tenPhong}</td>
                <td>${phong.soHang}</td>
                <td>${phong.soCot}</td>
                <td>${phong.tongSoGhe}</td>
                <td>
                    <a href="${pageContext.request.contextPath}/admin/phong?action=delete&id=${phong.id}" class="btn btn-sm btn-delete"
                       onclick="return confirm('Xóa phòng này sẽ xóa toàn bộ ghế, lịch chiếu và vé liên quan. Tiếp tục?');">Xóa</a>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty danhSachPhong}">
            <tr><td colspan="5" style="text-align:center;color:#999;">Chưa có phòng chiếu nào.</td></tr>
        </c:if>
        </tbody>
    </table>
</div>

<jsp:include page="common/footer.jsp" />
