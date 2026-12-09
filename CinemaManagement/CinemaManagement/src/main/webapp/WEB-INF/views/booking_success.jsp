<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Đặt vé thành công" scope="request" />
<jsp:include page="common/header.jsp" />

<div class="container">
    <div class="form-box" style="text-align:center;">
        <h2 style="color:#4caf50;margin-bottom:20px;">🎉 Đặt vé thành công!</h2>
        <p style="margin-bottom:10px;">Cảm ơn <strong>${tenKhach}</strong> đã đặt vé xem phim <strong>${lichChieu.tenPhim}</strong>.</p>
        <p style="margin-bottom:10px;">Suất chiếu: <fmt:formatDate value="${lichChieu.gioChieu}" pattern="HH:mm"/> -
            <fmt:formatDate value="${lichChieu.ngayChieu}" pattern="dd/MM/yyyy"/> • ${lichChieu.tenPhong}</p>
        <p style="margin-bottom:10px;">Số vé: <strong>${soVeDaDat}</strong></p>
        <p style="margin-bottom:20px;">Tổng tiền: <strong style="color:#4caf50;"><fmt:formatNumber value="${tongTien}" type="number"/>đ</strong></p>
        <a href="${pageContext.request.contextPath}/trang-chu" class="btn">Về trang chủ</a>
    </div>
</div>

<jsp:include page="common/footer.jsp" />
