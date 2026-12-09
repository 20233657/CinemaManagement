<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Chọn ghế - ${showtime.movieTitle}</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css?v=glass10">
</head>
<body>
<jsp:include page="/views/common/header.jsp" />

<div class="container">
  <h2 class="section-title"><c:out value="${showtime.movieTitle}" /></h2>
  <p style="margin-bottom:24px;color:var(--muted);">
    ${showtime.roomName} (${showtime.roomType}) &nbsp;|&nbsp;
    ${showtime.showDate} &nbsp;|&nbsp; ${showtime.startTime} - ${showtime.endTime}
  </p>

  <c:if test="${not empty sessionScope.bookingError}">
    <div class="alert alert-error" style="max-width:600px;margin:0 auto 20px;"><c:out value="${sessionScope.bookingError}" /></div>
    <c:remove var="bookingError" scope="session" />
  </c:if>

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

  <c:set var="pickerForm" value="bookingForm" />
  <%@ include file="/views/common/product_picker.jspf" %>

  <div class="booking-summary">
    <div class="summary-row"><span>Ghế đã chọn</span><span id="selectedSeatsText">Chưa chọn</span></div>
    <div class="summary-row"><span>Bắp nước &amp; quà</span><span id="shopText" style="text-align:right;max-width:60%;">Không</span></div>
    <div class="summary-row total"><span>Tổng tiền</span><span id="totalPrice">0 đ</span></div>

    <form method="post" action="${pageContext.request.contextPath}/booking/confirm" id="bookingForm">
      <input type="hidden" name="showtimeId" value="${showtime.showtimeId}">
      <div id="hiddenSeatInputs"></div>
      <div class="form-actions">
        <button type="submit" class="btn-red" id="confirmBtn" disabled>Xác nhận đặt vé</button>
      </div>
    </form>
    <p style="font-size:12px;color:var(--muted);margin-top:10px;">Bắp nước &amp; quà nhận tại quầy khi đến rạp, xuất trình mã QR của vé.</p>
  </div>
</div>

<jsp:include page="/views/common/footer.jsp" />

<script>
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
</script>
</body>
</html>
