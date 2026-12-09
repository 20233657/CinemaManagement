<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="${empty phim ? 'Thêm phim' : 'Sửa phim'} - CineAdmin" scope="request" />
<c:set var="pageHeading" value="${empty phim ? 'Thêm phim mới' : 'Sửa thông tin phim'}" scope="request" />
<c:set var="currentMenu" value="phim" scope="request" />
<jsp:include page="common/header.jsp" />

<div class="panel">
    <c:if test="${not empty loi}">
        <div class="alert alert-error">${loi}</div>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/admin/phim">
        <c:if test="${not empty phim}">
            <input type="hidden" name="id" value="${phim.id}">
        </c:if>

        <div class="form-grid">
            <div class="form-group full">
                <label>Tên phim</label>
                <input type="text" name="tenPhim" value="${phim.tenPhim}" required>
            </div>

            <div class="form-group full">
                <label>Mô tả</label>
                <textarea name="moTa">${phim.moTa}</textarea>
            </div>

            <div class="form-group">
                <label>Thể loại</label>
                <input type="text" name="theLoai" value="${phim.theLoai}" placeholder="VD: Hành động, Hài" required>
            </div>

            <div class="form-group">
                <label>Thời lượng (phút)</label>
                <input type="number" name="thoiLuong" value="${phim.thoiLuong}" min="1" required>
            </div>

            <div class="form-group">
                <label>Đạo diễn</label>
                <input type="text" name="daoDien" value="${phim.daoDien}">
            </div>

            <div class="form-group">
                <label>Diễn viên</label>
                <input type="text" name="dienVien" value="${phim.dienVien}">
            </div>

            <div class="form-group">
                <label>Ngày khởi chiếu</label>
                <fmt:formatDate value="${phim.ngayKhoiChieu}" pattern="yyyy-MM-dd" var="ngayKC"/>
                <input type="date" name="ngayKhoiChieu" value="${ngayKC}" required>
            </div>

            <div class="form-group">
                <label>Trạng thái</label>
                <select name="trangThai">
                    <option value="DANG_CHIEU" ${phim.trangThai == 'DANG_CHIEU' ? 'selected' : ''}>Đang chiếu</option>
                    <option value="SAP_CHIEU" ${phim.trangThai == 'SAP_CHIEU' ? 'selected' : ''}>Sắp chiếu</option>
                    <option value="NGUNG_CHIEU" ${phim.trangThai == 'NGUNG_CHIEU' ? 'selected' : ''}>Ngừng chiếu</option>
                </select>
            </div>

            <div class="form-group full">
                <label>URL Poster (ảnh)</label>
                <input type="text" name="posterUrl" value="${phim.posterUrl}" placeholder="https://...">
            </div>
        </div>

        <div style="margin-top:20px;">
            <button type="submit" class="btn">Lưu phim</button>
            <a href="${pageContext.request.contextPath}/admin/phim" class="btn btn-secondary">Hủy</a>
        </div>
    </form>
</div>

<jsp:include page="common/footer.jsp" />
