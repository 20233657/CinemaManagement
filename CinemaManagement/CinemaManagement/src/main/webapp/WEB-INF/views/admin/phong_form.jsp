<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Thêm phòng chiếu - CineAdmin" scope="request" />
<c:set var="pageHeading" value="Thêm phòng chiếu mới" scope="request" />
<c:set var="currentMenu" value="phong" scope="request" />
<jsp:include page="common/header.jsp" />

<div class="panel">
    <c:if test="${not empty loi}">
        <div class="alert alert-error">${loi}</div>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/admin/phong">
        <p style="margin-bottom:16px;color:#666;">
            Hệ thống sẽ tự động sinh sơ đồ ghế theo số hàng và số cột bạn nhập (hàng cuối cùng và áp chót sẽ là ghế VIP).
        </p>
        <div class="form-grid">
            <div class="form-group full">
                <label>Tên phòng</label>
                <input type="text" name="tenPhong" placeholder="VD: Phòng 3" required>
            </div>
            <div class="form-group">
                <label>Số hàng ghế</label>
                <input type="number" name="soHang" min="1" max="26" value="5" required>
            </div>
            <div class="form-group">
                <label>Số cột ghế</label>
                <input type="number" name="soCot" min="1" max="20" value="8" required>
            </div>
        </div>

        <div style="margin-top:20px;">
            <button type="submit" class="btn">Lưu phòng</button>
            <a href="${pageContext.request.contextPath}/admin/phong" class="btn btn-secondary">Hủy</a>
        </div>
    </form>
</div>

<jsp:include page="common/footer.jsp" />
