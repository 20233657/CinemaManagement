<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Đặt vé - ${lichChieu.tenPhim}" scope="request" />
<jsp:include page="common/header.jsp" />

<div class="container">
    <h2 class="section-title">Đặt vé: ${lichChieu.tenPhim}</h2>
    <p style="margin-bottom:20px;color:#aaa;">
        Suất chiếu: <fmt:formatDate value="${lichChieu.gioChieu}" pattern="HH:mm"/> -
        <fmt:formatDate value="${lichChieu.ngayChieu}" pattern="dd/MM/yyyy"/> •
        ${lichChieu.tenPhong} • Giá vé: <fmt:formatNumber value="${lichChieu.giaVe}" type="number"/>đ / ghế
    </p>

    <c:if test="${not empty loi}">
        <div class="alert alert-error">${loi}</div>
    </c:if>

    <div class="screen"></div>

    <div class="seat-legend">
        <span><span class="legend-box" style="background:#333;"></span>Ghế thường</span>
        <span><span class="legend-box" style="background:#6a3921;"></span>Ghế VIP</span>
        <span><span class="legend-box" style="background:#e63946;"></span>Đang chọn</span>
        <span><span class="legend-box" style="background:#444;"></span>Đã đặt</span>
    </div>

    <form id="bookingForm" method="post" action="${pageContext.request.contextPath}/datve">
        <input type="hidden" name="lichChieuId" value="${lichChieu.id}">

        <%-- Vẽ ghế theo hàng, dùng fn để lấy ký tự đầu (hàng) --%>
        <div class="seat-map">
        <c:forEach var="ghe" items="${danhSachGhe}" varStatus="status">
            <c:if test="${status.first || fn:substring(ghe.maGhe,0,1) != fn:substring(danhSachGhe[status.index-1].maGhe,0,1)}">
                <c:if test="${!status.first}"></div></c:if>
                <div class="seat-row">
            </c:if>
            <div class="seat ${ghe.loaiGhe eq 'VIP' ? 'vip' : ''} ${ghe.daDat ? 'taken' : ''}"
                 data-id="${ghe.id}" data-gia="${lichChieu.giaVe}"
                 onclick="${ghe.daDat ? '' : 'toggleSeat(this)'}">
                ${ghe.maGhe}
            </div>
            <c:if test="${status.last}"></div></c:if>
        </c:forEach>
        </div>

        <div class="form-box" style="margin-top:30px;">
            <p style="margin-bottom:14px;">Ghế đã chọn: <strong id="selectedSeatsText">Chưa chọn</strong></p>
            <p style="margin-bottom:14px;">Tổng tiền: <strong id="totalPrice" style="color:#4caf50;">0đ</strong></p>

            <label>Họ tên khách hàng</label>
            <input type="text" name="tenKhach" required>

            <label>Số điện thoại</label>
            <input type="text" name="sdtKhach" required>

            <button type="submit" class="btn" style="width:100%;">Xác nhận đặt vé</button>
        </div>
    </form>
</div>

<jsp:include page="common/footer.jsp" />

<script>
    var selected = [];
    function toggleSeat(el) {
        var id = el.getAttribute('data-id');
        var gia = parseFloat(el.getAttribute('data-gia'));
        var idx = selected.indexOf(id);
        if (idx > -1) {
            selected.splice(idx, 1);
            el.classList.remove('selected');
        } else {
            selected.push(id);
            el.classList.add('selected');
        }
        updateSummary(gia);
        syncHiddenInputs();
    }
    function updateSummary(giaVe) {
        document.getElementById('selectedSeatsText').innerText = selected.length ? selected.length + ' ghế' : 'Chưa chọn';
        document.getElementById('totalPrice').innerText = (selected.length * giaVe).toLocaleString('vi-VN') + 'đ';
    }
    function syncHiddenInputs() {
        document.querySelectorAll('input[name="gheId"]').forEach(function(i){ i.remove(); });
        var form = document.getElementById('bookingForm');
        selected.forEach(function(id) {
            var input = document.createElement('input');
            input.type = 'hidden';
            input.name = 'gheId';
            input.value = id;
            form.appendChild(input);
        });
    }
</script>
