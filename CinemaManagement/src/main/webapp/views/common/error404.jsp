<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>404 - Không tìm thấy trang</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css?v=glass10">
</head>
<body>
<jsp:include page="/views/common/header.jsp" />
<div class="container" style="text-align:center;padding:80px 20px;">
  <h1 style="font-size:60px;color:var(--accent);">404</h1>
  <p style="color:var(--muted);margin-bottom:20px;">Trang bạn tìm không tồn tại.</p>
  <a class="btn-red" href="${pageContext.request.contextPath}/HomeController">Về trang chủ</a>
</div>
<jsp:include page="/views/common/footer.jsp" />
</body>
</html>
