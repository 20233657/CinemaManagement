<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>${empty movie ? 'Thêm phim' : 'Sửa phim'} - Admin</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css?v=glass10">
</head>
<body>
<jsp:include page="/views/common/header.jsp" />

<div class="admin-wrapper">
  <jsp:include page="/views/common/admin_sidebar.jsp" />

  <div class="admin-content">
    <h2 class="section-title">${empty movie ? 'Thêm phim mới' : 'Sửa thông tin phim'}</h2>

    <div class="form-card" style="max-width:640px;margin:0;">
      <form method="post" action="${pageContext.request.contextPath}/admin/movies">
        <c:if test="${not empty movie}">
          <input type="hidden" name="movieId" value="${movie.movieId}">
        </c:if>

        <div class="form-group">
          <label>Tên phim</label>
          <input type="text" name="title" value="${movie.title}" required>
        </div>
        <div class="form-group">
          <label>Mô tả</label>
          <textarea name="description" rows="3">${movie.description}</textarea>
        </div>
        <div style="display:flex;gap:14px;">
          <div class="form-group" style="flex:1;">
            <label>Thời lượng (phút)</label>
            <input type="number" name="duration" value="${movie.duration}" required min="1">
          </div>
          <div class="form-group" style="flex:1;">
            <label>Thể loại</label>
            <input type="text" name="genre" value="${movie.genre}">
          </div>
        </div>
        <div style="display:flex;gap:14px;">
          <div class="form-group" style="flex:1;">
            <label>Đạo diễn</label>
            <input type="text" name="director" value="${movie.director}">
          </div>
          <div class="form-group" style="flex:1;">
            <label>Diễn viên</label>
            <input type="text" name="actors" value="${movie.actors}">
          </div>
        </div>
        <div class="form-group">
          <label>Link poster (URL ảnh)</label>
          <input type="text" name="posterUrl" value="${movie.posterUrl}">
        </div>
        <div class="form-group">
          <label>Link trailer (URL, có thể để trống)</label>
          <input type="text" name="trailerUrl" value="${movie.trailerUrl}">
        </div>
        <div style="display:flex;gap:14px;">
          <div class="form-group" style="flex:1;">
            <label>Ngày khởi chiếu</label>
            <input type="date" name="releaseDate" value="${movie.releaseDate}">
          </div>
          <div class="form-group" style="flex:1;">
            <label>Giới hạn độ tuổi</label>
            <select name="ageRating">
              <option value="P" ${movie.ageRating == 'P' ? 'selected' : ''}>P</option>
              <option value="C13" ${movie.ageRating == 'C13' ? 'selected' : ''}>C13</option>
              <option value="C16" ${movie.ageRating == 'C16' ? 'selected' : ''}>C16</option>
              <option value="C18" ${movie.ageRating == 'C18' ? 'selected' : ''}>C18</option>
            </select>
          </div>
        </div>
        <div class="form-group">
          <label>Trạng thái</label>
          <select name="status">
            <option value="SHOWING" ${movie.status == 'SHOWING' ? 'selected' : ''}>Đang chiếu</option>
            <option value="COMING_SOON" ${movie.status == 'COMING_SOON' ? 'selected' : ''}>Sắp chiếu</option>
            <option value="ENDED" ${movie.status == 'ENDED' ? 'selected' : ''}>Ngừng chiếu</option>
          </select>
        </div>
        <div class="form-group">
          <label style="display:flex;gap:8px;align-items:center;font-weight:600;">
            <input type="checkbox" name="featured" style="width:auto;" ${movie.featured ? 'checked' : ''}>
            🔥 Phim hot - hiện trên banner trang chủ của khách
          </label>
        </div>

        <div class="form-actions">
          <button type="submit" class="btn-red">Lưu phim</button>
        </div>
      </form>
    </div>
  </div>
</div>

<jsp:include page="/views/common/footer.jsp" />
</body>
</html>
