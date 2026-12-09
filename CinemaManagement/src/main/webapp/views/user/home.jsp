<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Cinema Đông Á - Đặt vé xem phim online</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css?v=glass15">
</head>
<body>
<jsp:include page="/views/common/header.jsp" />

<%-- Dải poster hai bên + tranh trang trí: chỉ hiện trên màn hình rộng, dùng dữ liệu phim thật --%>
<c:if test="${empty sessionScope.user or sessionScope.user.role == 'CUSTOMER'}">
  <div class="stage-lights" aria-hidden="true"><i class="l1"></i><i class="l2"></i><i class="l3"></i><i class="r1"></i><i class="r2"></i><i class="r3"></i><i class="u1"></i><i class="u2"></i></div>
  <div class="side-strip left" aria-hidden="true"></div>
  <div class="side-strip right" aria-hidden="true"></div>
  <div class="side-deco left" aria-hidden="true"></div>
  <div class="side-deco right" aria-hidden="true"></div>
  <c:if test="${not empty featuredMovies or not empty showingMovies}">
    <aside class="side-rail side-left" aria-label="Phim nổi bật">
      <div class="rail-title"><svg viewBox="0 0 24 24" fill="currentColor" aria-hidden="true"><path d="m12 2 3.1 6.3 6.9 1-5 4.9 1.2 6.9L12 17.8 5.8 21.1 7 14.2 2 9.3l6.9-1z"/></svg>Phim nổi bật</div>
      <c:forEach var="m" items="${not empty featuredMovies ? featuredMovies : showingMovies}" end="2">
        <a class="rail-poster" href="${ctx}/movie?id=${m.movieId}" title="<c:out value='${m.title}' />"><img src="<c:url value='${m.posterUrl}'/>" alt="<c:out value='${m.title}' />" loading="lazy"></a>
      </c:forEach>
    </aside>
  </c:if>
  <c:if test="${not empty comingSoonMovies}">
    <aside class="side-rail side-right" aria-label="Phim sắp chiếu">
      <div class="rail-title"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" aria-hidden="true"><circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/></svg>Phim sắp chiếu</div>
      <c:forEach var="m" items="${comingSoonMovies}" end="2">
        <a class="rail-poster" href="${ctx}/movie?id=${m.movieId}" title="<c:out value='${m.title}' />"><img src="<c:url value='${m.posterUrl}'/>" alt="<c:out value='${m.title}' />" loading="lazy"></a>
      </c:forEach>
    </aside>
  </c:if>
</c:if>

<%-- Banner phim hot: chỉ hiển thị cho khách vãng lai và tài khoản khách hàng, ẩn với nhân viên/quản trị --%>
<c:if test="${empty sessionScope.user or sessionScope.user.role == 'CUSTOMER'}">
  <c:choose>
    <c:when test="${not empty featuredMovies}">
      <section class="hero-carousel" id="heroCarousel">
        <c:forEach var="m" items="${featuredMovies}" varStatus="st">
          <div class="hero-slide ${st.first ? 'active' : ''}">
            <c:choose>
              <c:when test="${not empty m.backdropUrl}">
                <div class="hero-bg" style="background-image:url('<c:url value='${m.backdropUrl}'/>');"></div>
              </c:when>
              <c:otherwise>
                <div class="hero-bg" style="background-image:url('<c:url value='${m.posterUrl}'/>');filter:blur(18px) brightness(.55);transform:scale(1.15);"></div>
              </c:otherwise>
            </c:choose>
            <div class="hero-content">
              <div class="hero-copy">
                <span class="hot-badge">${m.featured ? '🔥 Phim hot đang chiếu' : 'Đang chiếu'}</span>
                <h1><c:out value="${m.title}" /></h1>
                <div class="hero-meta">
                  <span>${m.ageRating}</span>
                  <span><c:out value="${m.genre}" /></span>
                  <span>${m.duration} phút</span>
                  <c:if test="${m.status != 'SHOWING'}"><span>Khởi chiếu ${m.releaseDate}</span></c:if>
                </div>
                <p class="hero-desc"><c:out value="${fn:substring(m.description, 0, 170)}" />...</p>
                <div class="hero-actions">
                  <a class="btn-red" href="${ctx}/movie?id=${m.movieId}">${m.status == 'SHOWING' ? 'Mua vé ngay' : 'Xem chi tiết'}</a>
                  <a class="btn-ghost" href="${ctx}/schedule">Lịch chiếu hôm nay</a>
                </div>
              </div>
              <div class="hero-showcase">
                <img class="hero-poster" src="<c:url value='${m.posterUrl}'/>" alt="<c:out value='${m.title}' />">
                <div class="hero-ticket">
                  <span>Suất chiếu</span>
                  <strong>2D / 3D / IMAX</strong>
                </div>
              </div>
            </div>
          </div>
        </c:forEach>
        <c:if test="${fn:length(featuredMovies) > 1}">
          <button type="button" class="hero-arrow hero-prev" aria-label="Phim trước">&#10094;</button>
          <button type="button" class="hero-arrow hero-next" aria-label="Phim sau">&#10095;</button>
          <div class="hero-dots">
            <c:forEach var="m" items="${featuredMovies}" varStatus="st"><span class="hero-dot ${st.first ? 'active' : ''}"></span></c:forEach>
          </div>
        </c:if>
      </section>
    </c:when>
    <c:otherwise>
      <section class="hero-banner">
        <div class="hero-bg static"></div>
        <div class="hero-banner-inner">
          <h1>Cinema Đông Á</h1>
          <p>Lịch chiếu mới, ghế đẹp, vé điện tử và quầy bắp nước sẵn sàng cho buổi phim tối nay.</p>
          <a class="btn-red" href="${ctx}/movies?status=SHOWING">Xem phim đang chiếu</a>
        </div>
      </section>
    </c:otherwise>
  </c:choose>
</c:if>

<section class="booking-strip">
  <div class="booking-strip-inner">
    <div class="booking-title">
      <span>Mua vé nhanh</span>
      <strong>Chọn phim đang chiếu tại Cinema Đông Á</strong>
    </div>
    <div class="booking-actions">
      <a href="${ctx}/movies?status=SHOWING">Phim đang chiếu</a>
      <a href="${ctx}/movies?status=COMING_SOON">Phim sắp chiếu</a>
      <a href="${ctx}/schedule">Lịch chiếu</a>
      <a href="${ctx}/account/tickets">Vé của tôi</a>
    </div>
  </div>
</section>

<div class="container">
  <h2 class="section-title">Phim đang chiếu<a class="see-all" href="${ctx}/movies?status=SHOWING">Xem tất cả &rarr;</a></h2>
  <div class="movie-grid">
    <c:forEach var="m" items="${showingMovies}">
      <a class="movie-card" href="${ctx}/movie?id=${m.movieId}">
        <c:if test="${m.featured}"><span class="hot-tag">HOT</span></c:if>
        <img src="<c:url value='${m.posterUrl}'/>" alt="<c:out value='${m.title}' />">
        <div class="info">
          <span class="badge age">${m.ageRating}</span>
          <div class="title"><c:out value="${m.title}" /></div>
          <div class="meta"><c:out value="${m.genre}" /> &middot; ${m.duration} phút</div>
        </div>
      </a>
    </c:forEach>
    <c:if test="${empty showingMovies}">
      <div class="empty-state">Hiện chưa có phim đang chiếu.</div>
    </c:if>
  </div>
</div>

<section class="cinema-experience">
  <div class="experience-inner">
    <div class="experience-copy">
      <span class="section-kicker">Không gian rạp</span>
      <h2>Âm thanh lớn, ghế êm, quầy dịch vụ ngay trước giờ chiếu</h2>
      <p>Sảnh chờ sáng, phòng chiếu tối ưu tầm nhìn và quầy bắp nước phục vụ trước mỗi suất chiếu giúp buổi xem phim trọn vẹn hơn.</p>
    </div>
    <div class="experience-grid">
      <article class="experience-card large">
        <img src="${ctx}/assets/img/site/auditorium.svg" alt="Phòng chiếu Cinema Đông Á">
        <div>
          <strong>Phòng chiếu tiêu chuẩn</strong>
          <span>2D, 3D, IMAX, ghế VIP và ghế đôi.</span>
        </div>
      </article>
      <article class="experience-card">
        <img src="${ctx}/assets/img/site/concession.svg" alt="Quầy bắp nước Cinema Đông Á">
        <div>
          <strong>Bắp nước &amp; quà lưu niệm</strong>
          <span>Đặt kèm vé, nhận nhanh tại quầy.</span>
        </div>
      </article>
    </div>
  </div>
</section>

<div class="container">
  <h2 class="section-title">Phim sắp chiếu<a class="see-all" href="${ctx}/movies?status=COMING_SOON">Xem tất cả &rarr;</a></h2>
  <div class="movie-grid">
    <c:forEach var="m" items="${comingSoonMovies}">
      <a class="movie-card" href="${ctx}/movie?id=${m.movieId}">
        <img src="<c:url value='${m.posterUrl}'/>" alt="<c:out value='${m.title}' />">
        <div class="info">
          <span class="badge">Sắp chiếu</span>
          <div class="title"><c:out value="${m.title}" /></div>
          <div class="meta"><c:out value="${m.genre}" /> &middot; ${m.duration} phút</div>
        </div>
      </a>
    </c:forEach>
    <c:if test="${empty comingSoonMovies}">
      <div class="empty-state">Hiện chưa có phim sắp chiếu.</div>
    </c:if>
  </div>
</div>

<c:if test="${not empty highlightProducts}">
<div class="container">
  <h2 class="section-title">Bắp nước &amp; quà lưu niệm</h2>
  <p style="color:var(--muted);margin:-6px 0 16px;font-size:14px;">Chọn mua cùng vé ở bước chọn ghế, nhận tại quầy bắp nước khi đến rạp.</p>
  <div class="shop-grid">
    <c:forEach var="p" items="${highlightProducts}">
      <div class="shop-item">
        <img src="<c:url value='${p.image}'/>" alt="<c:out value='${p.name}' />">
        <div class="shop-name"><c:out value="${p.name}" /></div>
        <div class="shop-desc"><c:out value="${p.description}" /></div>
        <div class="shop-price"><fmt:formatNumber value="${p.price}" type="number" /> đ</div>
      </div>
    </c:forEach>
  </div>
</div>
</c:if>

<jsp:include page="/views/common/footer.jsp" />

<script>
(function () {
  const root = document.getElementById('heroCarousel');
  if (!root) return;
  const slides = Array.from(root.querySelectorAll('.hero-slide'));
  const dots = Array.from(root.querySelectorAll('.hero-dot'));
  let i = 0, timer = null;
  function go(n) {
    i = (n + slides.length) % slides.length;
    slides.forEach((s, k) => s.classList.toggle('active', k === i));
    dots.forEach((d, k) => d.classList.toggle('active', k === i));
  }
  function start() { if (slides.length > 1 && !timer) timer = setInterval(() => go(i + 1), 5500); }
  function stop() { clearInterval(timer); timer = null; }
  const prev = root.querySelector('.hero-prev'), next = root.querySelector('.hero-next');
  if (prev) prev.onclick = () => go(i - 1);
  if (next) next.onclick = () => go(i + 1);
  dots.forEach((d, k) => d.onclick = () => go(k));
  root.addEventListener('mouseenter', stop);
  root.addEventListener('mouseleave', start);
  start();
})();
</script>
</body>
</html>
