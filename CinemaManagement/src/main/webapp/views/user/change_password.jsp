<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Đổi mật khẩu</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css?v=glass10">
</head>
<body>
<jsp:include page="/views/common/header.jsp" />
<div class="container">
  <div class="form-card">
    <h2>Đổi mật khẩu</h2>
    <c:if test="${sessionScope.user.mustChangePassword}">
      <div class="alert alert-error">Tài khoản của bạn được tạo hộ tại quầy. Vì an toàn, hãy đặt mật khẩu mới trước khi tiếp tục.</div>
    </c:if>
    <c:if test="${not empty error}"><div class="alert alert-error"><c:out value="${error}" /></div></c:if>
    <form method="post" action="${pageContext.request.contextPath}/account/password">
      <div class="form-group"><label>Mật khẩu hiện tại</label><input type="password" name="currentPassword" required></div>
      <div class="form-group"><label>Mật khẩu mới (tối thiểu 8 ký tự)</label><input type="password" name="newPassword" required minlength="6"></div>
      <div class="form-group"><label>Nhập lại mật khẩu mới</label><input type="password" name="confirmPassword" required minlength="6"></div>
      <div class="form-actions"><button type="submit" class="btn-red">Đổi mật khẩu</button></div>
    </form>
  </div>
</div>
<jsp:include page="/views/common/footer.jsp" />
</body>
</html>
