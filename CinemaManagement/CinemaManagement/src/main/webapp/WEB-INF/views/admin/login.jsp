<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Đăng nhập quản trị - CinePlex</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/admin.css">
</head>
<body>
<div class="login-page">
    <div class="login-box">
        <h1>CineAdmin</h1>
        <p class="subtitle">Đăng nhập để quản lý rạp chiếu phim</p>

        <c:if test="${not empty loi}">
            <div class="alert alert-error">${loi}</div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/admin/login">
            <div class="form-group">
                <label>Tên đăng nhập</label>
                <input type="text" name="username" required autofocus>
            </div>
            <div class="form-group">
                <label>Mật khẩu</label>
                <input type="password" name="password" required>
            </div>
            <button type="submit" class="btn">Đăng nhập</button>
        </form>
        <p style="text-align:center;margin-top:16px;font-size:12.5px;color:#999;">
            Mặc định: admin / admin123
        </p>
    </div>
</div>
</body>
</html>
