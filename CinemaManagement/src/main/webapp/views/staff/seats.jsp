<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Bán vé - ${showtime.movieTitle}</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css?v=glass10">
</head>
<body>
<jsp:include page="/views/common/header.jsp" />

<div class="admin-wrapper">
  <jsp:include page="/views/common/staff_sidebar.jsp" />

  <div class="admin-content">
    <h2 class="section-title" style="margin-bottom:6px;"><c:out value="${showtime.movieTitle}" /></h2>
    <p style="margin-bottom:18px;color:var(--muted);">
      <c:out value="${showtime.roomName}" /> (${showtime.roomType}) &nbsp;|&nbsp; ${showtime.showDate} &nbsp;|&nbsp; ${showtime.startTime} - ${showtime.endTime}
      &nbsp;|&nbsp; <a href="${pageContext.request.contextPath}/staff/counter">&larr; Đổi suất chiếu</a>
    </p>

    <c:if test="${not empty sessionScope.staffError}">
      <div class="alert alert-error"><c:out value="${sessionScope.staffError}" /></div>
      <c:remove var="staffError" scope="session" />
    </c:if>

    <div class="staff-grid">
      <div>
        <div class="panel">
          <div class="screen-line">
            <div class="bar"></div>
            <div style="font-size:12px;color:var(--muted);">MÀN HÌNH</div>
          </div>
          <div class="seat-map">
          <c:forEach var="rowEntry" items="${seatMap}">
            <div class="seat-row">
              <div class="seat-row-label">${rowEntry.key}</div>
              <c:forEach var="seat" items="${rowEntry.value}">
                <div class="seat ${fn:toLowerCase(seat.seatType)} ${seat.booked ? 'booked' : ''}"
                     data-seat-id="${seat.seatId}" data-seat-code="${seat.seatCode}" data-price="${seat.price}"
                     title="${seat.seatCode} - <fmt:formatNumber value='${seat.price}' type='number'/> đ"
                     onclick="toggleSeat(this)">${seat.seatNumber}</div>
              </c:forEach>
            </div>
          </c:forEach>
          <c:if test="${empty seatMap}"><div class="empty-state">Phòng chiếu này chưa có sơ đồ ghế.</div></c:if>
        </div>
        <div class="seat-legend">
          <div class="item"><div class="legend-box" style="background:rgba(255,255,255,.1);border:1.5px solid rgba(255,255,255,.4);"></div> Thường <fmt:formatNumber value="${priceNormal}" type="number"/> đ</div>
          <div class="item"><div class="legend-box" style="background:rgba(255,255,255,.1);border:1.5px solid #ffc247;"></div> VIP <fmt:formatNumber value="${priceVip}" type="number"/> đ</div>
          <div class="item"><div class="legend-box" style="background:rgba(255,255,255,.1);border:1.5px solid #ff78be;width:30px;"></div> Ghế đôi (2 người) <fmt:formatNumber value="${priceCouple}" type="number"/> đ</div>
          <div class="item"><div class="legend-box" style="background:linear-gradient(135deg,#ff5a3c,#e11d2e);"></div> Đang chọn</div>
          <div class="item"><div class="legend-box" style="background:rgba(255,255,255,.18);"></div> Đã bán</div>
        </div>
        </div>

        <c:set var="pickerForm" value="sellForm" />
        <div class="panel" style="margin-top:20px;">
          <%@ include file="/views/common/product_picker.jspf" %>
        </div>
      </div>

      <form method="post" action="${pageContext.request.contextPath}/staff/sell" id="sellForm" class="panel">
        <input type="hidden" name="showtimeId" value="${showtime.showtimeId}">
        <div id="hiddenSeatInputs"></div>

        <div class="summary-row"><span>Ghế đã chọn</span><span id="selectedSeatsText">Chưa chọn</span></div>
        <div class="summary-row"><span>Bắp nước &amp; quà</span><span id="shopText" style="text-align:right;max-width:60%;">Không</span></div>
        <div class="summary-row total"><span>Tổng tiền</span><span id="totalPrice">0 đ</span></div>

        <h4 class="panel-title">Khách hàng</h4>

        <label class="mode-opt"><input type="radio" name="mode" value="WALKIN" checked> Khách <b>không</b> tạo tài khoản (bán vé &amp; in luôn)</label>
        <div class="mode-box" id="box-WALKIN">
          <div class="form-group"><label>Tên khách (không bắt buộc)</label><input type="text" name="walkinName" maxlength="100"></div>
          <div class="form-group"><label>Số điện thoại (không bắt buộc)</label><input type="text" name="walkinPhone" maxlength="15"></div>
        </div>

        <label class="mode-opt"><input type="radio" name="mode" value="EXISTING"> Khách <b>đã có</b> tài khoản</label>
        <div class="mode-box" id="box-EXISTING" style="display:none;">
          <div class="form-group">
            <label>Tên đăng nhập / SĐT / email của khách</label>
            <div style="display:flex;gap:8px;">
              <input type="text" id="lookupQ" placeholder="VD: 0901111111">
              <button type="button" class="btn-red" style="padding:8px 16px;" onclick="lookupCustomer()">Tìm</button>
            </div>
          </div>
          <input type="hidden" name="existingUserId" id="existingUserId" value="">
          <div id="lookupResult" class="lookup-result"></div>
        </div>

        <label class="mode-opt"><input type="radio" name="mode" value="NEW"> <b>Tạo tài khoản mới</b> cho khách</label>
        <div class="mode-box" id="box-NEW" style="display:none;">
          <p style="font-size:12px;color:var(--muted);margin-bottom:8px;">Chỉ tạo khi khách đồng ý. Khách sẽ phải đổi mật khẩu ở lần đăng nhập đầu tiên.</p>
          <div class="form-group"><label>Họ tên *</label><input type="text" name="newFullName" maxlength="100"></div>
          <div class="form-group"><label>Số điện thoại *</label><input type="text" name="newPhone" maxlength="11"></div>
          <div class="form-group"><label>Email (không bắt buộc)</label><input type="text" name="newEmail" maxlength="100"></div>
          <div class="form-group"><label>Tên đăng nhập (để trống = dùng SĐT)</label><input type="text" name="newUsername" maxlength="50"></div>
          <div class="form-group"><label>Mật khẩu tạm (để trống = hệ thống tự tạo 6 số)</label><input type="text" name="newPassword" maxlength="50"></div>
        </div>

        <h4 class="panel-title">Thanh toán</h4>
        <div class="form-group">
          <select name="paymentMethod">
            <option value="CASH">Tiền mặt</option>
            <option value="CARD">Thẻ</option>
            <option value="TRANSFER">Chuyển khoản</option>
          </select>
        </div>

        <div class="form-actions">
          <button type="submit" class="btn-red" id="confirmBtn" disabled>Thanh toán &amp; in vé</button>
        </div>
      </form>
    </div>
  </div>
</div>

<jsp:include page="/views/common/footer.jsp" />

<script>
const ctx = '${pageContext.request.contextPath}';
let selected = [];

function toggleSeat(el) {
  if (el.classList.contains('booked')) return;
  const seatId = el.dataset.seatId, seatCode = el.dataset.seatCode, price = parseFloat(el.dataset.price);
  if (el.classList.contains('selected')) {
    el.classList.remove('selected');
    selected = selected.filter(s => s.id !== seatId);
  } else {
    el.classList.add('selected');
    selected.push({ id: seatId, code: seatCode, price: price });
  }
  render();
}

function render() {
  const seatsTotal = selected.reduce((t, s) => t + s.price, 0);
  const shop = (typeof shopTotal === 'function') ? shopTotal() : 0;
  document.getElementById('selectedSeatsText').textContent =
      selected.length ? selected.map(s => s.code).join(', ') : 'Chưa chọn';
  const shopEl = document.getElementById('shopText');
  if (shopEl) shopEl.textContent = (typeof shopSummary === 'function') ? shopSummary() : 'Không';
  document.getElementById('totalPrice').textContent = (seatsTotal + shop).toLocaleString('vi-VN') + ' đ';
  document.getElementById('confirmBtn').disabled = selected.length === 0;

  const box = document.getElementById('hiddenSeatInputs');
  box.innerHTML = '';
  selected.forEach(s => {
    const input = document.createElement('input');
    input.type = 'hidden'; input.name = 'seatIds'; input.value = s.id;
    box.appendChild(input);
  });
}

document.querySelectorAll('input[name="mode"]').forEach(r => r.addEventListener('change', () => {
  ['WALKIN', 'EXISTING', 'NEW'].forEach(m => {
    document.getElementById('box-' + m).style.display = (r.value === m && r.checked) ? 'block' : 'none';
  });
}));

function lookupCustomer() {
  const q = document.getElementById('lookupQ').value.trim();
  const out = document.getElementById('lookupResult');
  document.getElementById('existingUserId').value = '';
  if (!q) { out.textContent = 'Nhập thông tin để tìm.'; out.className = 'lookup-result bad'; return; }
  fetch(ctx + '/staff/lookup?q=' + encodeURIComponent(q))
    .then(r => r.json())
    .then(d => {
      if (d.found) {
        document.getElementById('existingUserId').value = d.userId;
        out.textContent = '✔ ' + d.fullName + ' (' + d.username + (d.phone ? ' - ' + d.phone : '') + ')';
        out.className = 'lookup-result ok';
      } else {
        out.textContent = 'Không tìm thấy tài khoản. Có thể tạo mới cho khách.';
        out.className = 'lookup-result bad';
      }
    })
    .catch(() => { out.textContent = 'Lỗi tra cứu, thử lại.'; out.className = 'lookup-result bad'; });
}

document.getElementById('sellForm').addEventListener('submit', e => {
  const mode = document.querySelector('input[name="mode"]:checked').value;
  const f = e.target;
  if (mode === 'EXISTING' && !f.existingUserId.value) {
    alert('Hãy nhập thông tin và bấm "Tìm" để chọn tài khoản của khách.'); e.preventDefault(); return;
  }
  if (mode === 'NEW' && (!f.newFullName.value.trim() || !f.newPhone.value.trim())) {
    alert('Vui lòng nhập họ tên và số điện thoại để tạo tài khoản.'); e.preventDefault(); return;
  }
  if (!confirm('Xác nhận đã thu tiền và in vé?')) e.preventDefault();
});
</script>
</body>
</html>
