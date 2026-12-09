<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Quản lý phim - CineAdmin" scope="request" />
<c:set var="pageHeading" value="Quản lý phim" scope="request" />
<c:set var="currentMenu" value="phim" scope="request" />
<jsp:include page="common/header.jsp" />

<div class="panel">
    <div class="panel-header">
        <h2>Danh sách phim (${danhSachPhim.size()})</h2>
        <a href="${pageContext.request.contextPath}/admin/phim?action=new" class="btn">+ Thêm phim mới</a>
    </div>

    <table>
        <thead>
        <tr>
            <th>Poster</th>
            <th>Tên phim</th>
            <th>Thể loại</th>
            <th>Thời lượng</th>
            <th>Khởi chiếu</th>
            <th>Trạng thái</th>
            <th>Hành động</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="phim" items="${danhSachPhim}">
            <tr>
                <td><img class="thumb" src="${phim.posterUrl}" alt=""></td>
                <td>${phim.tenPhim}</td>
                <td>${phim.theLoai}</td>
                <td>${phim.thoiLuong} phút</td>
                <td><fmt:formatDate value="${phim.ngayKhoiChieu}" pattern="dd/MM/yyyy"/></td>
                <td>
                    <span class="status-tag status-${fn:toLowerCase(phim.trangThai)}">
                        <c:choose>
                            <c:when test="${phim.trangThai == 'DANG_CHIEU'}">Đang chiếu</c:when>
                            <c:when test="${phim.trangThai == 'SAP_CHIEU'}">Sắp chiếu</c:when>
                            <c:otherwise>Ngừng chiếu</c:otherwise>
                        </c:choose>
                    </span>
                </td>
                <td>
                    <a href="${pageContext.request.contextPath}/admin/phim?action=edit&id=${phim.id}" class="btn btn-sm btn-edit">Sửa</a>
                    <a href="${pageContext.request.contextPath}/admin/phim?action=delete&id=${phim.id}" class="btn btn-sm btn-delete"
                       onclick="return confirm('Bạn có chắc muốn xóa phim này? Toàn bộ lịch chiếu và vé liên quan cũng sẽ bị xóa.');">Xóa</a>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty danhSachPhim}">
            <tr><td colspan="7" style="text-align:center;color:#999;">Chưa có phim nào.</td></tr>
        </c:if>
        </tbody>
    </table>
</div>

<jsp:include page="common/footer.jsp" />
