<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<footer class="main-footer">
  <div class="footer-inner">
    <div>
      <div class="footer-brand">Cinema Đông Á</div>
      <div class="footer-meta">Đặt vé online, vé điện tử, quầy bắp nước và soát vé QR.</div>
    </div>
    <div class="footer-meta">Hotline: 1900 2606 &nbsp;|&nbsp; Mở cửa: 08:00 - 23:30<br>
      <span style="font-size:11px;opacity:.7;">Hình ảnh phim: nguồn TMDB. This product uses the TMDB API but is not endorsed or certified by TMDB.</span></div>
  </div>
</footer>
<script>
/* Hiệu ứng ánh sáng kính phản chiếu theo con trỏ chuột (chỉ trang trí) */
(function () {
  if (window.matchMedia && window.matchMedia('(pointer: coarse)').matches) return;
  document.addEventListener('pointermove', function (e) {
    var el = e.target.closest && e.target.closest('.movie-card, .stat-card, .shop-item, .panel, .room-block, .experience-card');
    if (!el) return;
    var r = el.getBoundingClientRect();
    el.style.setProperty('--mx', (e.clientX - r.left) + 'px');
    el.style.setProperty('--my', (e.clientY - r.top) + 'px');
  }, { passive: true });
})();
</script>
<jsp:include page="/views/common/chatbot.jsp" />
