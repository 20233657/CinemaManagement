<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Đăng nhập - Cinema Đông Á</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css?v=glass10">
</head>
<body>
<jsp:include page="/views/common/header.jsp" />

<div class="form-card">
  <h2>Đăng nhập</h2>

  <c:if test="${not empty error}"><div class="alert alert-error">${error}</div></c:if>
  <c:if test="${not empty success}"><div class="alert alert-success">${success}</div></c:if>

  <form method="post" action="${pageContext.request.contextPath}/login">
    <div class="form-group">
      <label>Tên đăng nhập</label>
      <input type="text" name="username" required autofocus>
    </div>
    <div class="form-group">
      <label>Mật khẩu</label>
      <input type="password" name="password" required>
    </div>
    <div class="form-actions">
      <button type="submit" class="btn-red">Đăng nhập</button>
    </div>
  </form>

  <div class="form-footer">
    Chưa có tài khoản? <a href="${pageContext.request.contextPath}/register" style="color:var(--accent);font-weight:600;">Đăng ký ngay</a>
  </div>
  <div class="form-footer" style="margin-top:6px;color:var(--muted);">
    Demo admin: <b>admin</b> / <b>123456</b> &nbsp;|&nbsp; Demo khách: <b>khachhang1</b> / <b>123456</b>
  </div>
</div>

<jsp:include page="/views/common/footer.jsp" />
</body>
</html>
