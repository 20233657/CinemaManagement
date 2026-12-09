<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="${empty ve ? 'Thêm vé' : 'Sửa vé'} - CineAdmin" scope="request" />
<c:set var="pageHeading" value="${empty ve ? 'Thêm vé thủ công' : 'Sửa vé'}" scope="request" />
<c:set var="currentMenu" value="ve" scope="request" />
<jsp:include page="common/header.jsp" />

<div class="panel">
    <c:if test="${not empty loi}">
        <div class="alert alert-error">${loi}</div>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/admin/ve" id="veForm">
        <c:if test="${not empty ve}">
            <input type="hidden" name="id" value="${ve.id}">
        </c:if>
        <input type="hidden" name="gheId" id="gheIdInput" value="${ve.gheId}">

        <div class="form-grid">
            <div class="form-group full">
                <label>Suất chiếu</label>
                <select name="lichChieuId" id="lichChieuSelect" required onchange="taiDanhSachGhe()">
                    <option value="">-- Chọn suất chiếu --</option>
                    <c:forEach var="lc" items="${danhSachLichChieu}">
                        <option value="${lc.id}" data-gia="${lc.giaVe}" ${ve.lichChieuId == lc.id ? 'selected' : ''}>
                            ${lc.tenPhim} - ${lc.tenPhong} -
                            <fmt:formatDate value="${lc.gioChieu}" pattern="HH:mm"/>
                            <fmt:formatDate value="${lc.ngayChieu}" pattern=" dd/MM/yyyy"/>
                        </option>
                    </c:forEach>
                </select>
            </div>

            <div class="form-group full">
                <label>Chọn ghế</label>
                <div id="gheContainer" style="display:flex;flex-wrap:wrap;gap:8px;padding:10px;background:#f4f5f9;border-radius:6px;min-height:50px;">
                    <span style="color:#999;">Vui lòng chọn suất chiếu để hiển thị sơ đồ ghế.</span>
                </div>
                <p style="margin-top:8px;font-size:13px;color:#555;">Ghế đang chọn: <strong id="gheDangChonText">${ve.maGhe != null ? ve.maGhe : 'Chưa chọn'}</strong></p>
            </div>

            <div class="form-group">
                <label>Tên khách hàng</label>
                <input type="text" name="tenKhach" value="${ve.tenKhach}" required>
            </div>

            <div class="form-group">
                <label>Số điện thoại</label>
                <input type="text" name="sdtKhach" value="${ve.sdtKhach}">
            </div>

            <div class="form-group">
                <label>Giá vé (VNĐ)</label>
                <input type="number" name="giaVe" id="giaVeInput" value="${ve.giaVe}" min="0" step="1000" required>
            </div>

            <div class="form-group">
                <label>Trạng thái</label>
                <select name="trangThai">
                    <option value="DA_DAT" ${ve.trangThai == 'DA_DAT' ? 'selected' : ''}>Đã đặt</option>
                    <option value="DA_THANH_TOAN" ${ve.trangThai == 'DA_THANH_TOAN' ? 'selected' : ''}>Đã thanh toán</option>
                    <option value="DA_HUY" ${ve.trangThai == 'DA_HUY' ? 'selected' : ''}>Đã hủy</option>
                </select>
            </div>
        </div>

        <div style="margin-top:20px;">
            <button type="submit" class="btn">Lưu vé</button>
            <a href="${pageContext.request.contextPath}/admin/ve" class="btn btn-secondary">Hủy</a>
        </div>
    </form>
</div>

<jsp:include page="common/footer.jsp" />

<script>
    var contextPath = '${pageContext.request.contextPath}';
    var gheIdHienTai = '${ve.gheId}'; // Nếu đang sửa vé, giữ lại ghế đã chọn ban đầu

    function taiDanhSachGhe() {
        var select = document.getElementById('lichChieuSelect');
        var lichChieuId = select.value;
        var gia = select.options[select.selectedIndex] ? select.options[select.selectedIndex].getAttribute('data-gia') : null;
        if (gia) {
            document.getElementById('giaVeInput').value = gia;
        }
        if (!lichChieuId) return;

        fetch(contextPath + '/admin/ve?action=ghetheoshow&lichChieuId=' + lichChieuId)
            .then(function(res) { return res.json(); })
            .then(function(ghes) {
                var container = document.getElementById('gheContainer');
                container.innerHTML = '';
                ghes.forEach(function(g) {
                    var btn = document.createElement('button');
                    btn.type = 'button';
                    btn.innerText = g.maGhe;
                    btn.style.padding = '8px 12px';
                    btn.style.borderRadius = '6px';
                    btn.style.border = '1px solid #ccc';
                    btn.style.cursor = 'pointer';
                    btn.style.background = g.loaiGhe === 'VIP' ? '#f6e2c4' : '#fff';

                    var laGheHienTai = (String(g.id) === String(gheIdHienTai));

                    if (g.daDat && !laGheHienTai) {
                        btn.disabled = true;
                        btn.style.background = '#e0e0e0';
                        btn.style.color = '#999';
                        btn.title = 'Ghế đã có người đặt';
                    } else {
                        btn.onclick = function() {
                            document.querySelectorAll('#gheContainer button').forEach(function(b) {
                                b.style.outline = 'none';
                            });
                            btn.style.outline = '3px solid #e63946';
                            document.getElementById('gheIdInput').value = g.id;
                            document.getElementById('gheDangChonText').innerText = g.maGhe;
                        };
                    }
                    if (laGheHienTai) {
                        btn.style.outline = '3px solid #e63946';
                    }
                    container.appendChild(btn);
                });
            })
            .catch(function(err) {
                document.getElementById('gheContainer').innerHTML = '<span style="color:red;">Lỗi tải danh sách ghế.</span>';
            });
    }

    // Nếu đang ở trang sửa vé và đã có suất chiếu chọn sẵn, tự động tải ghế khi trang load
    window.onload = function() {
        var select = document.getElementById('lichChieuSelect');
        if (select.value) {
            taiDanhSachGhe();
        }
    };
</script>
