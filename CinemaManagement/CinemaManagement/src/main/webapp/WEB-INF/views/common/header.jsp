<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${not empty pageTitle ? pageTitle : 'CGV Cinema - Đặt vé xem phim'}</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="navbar">
    <a href="${pageContext.request.contextPath}/trang-chu" class="logo">CINE<span>PLEX</span></a>
    <nav>
        <a href="${pageContext.request.contextPath}/trang-chu">Trang chủ</a>
        <a href="${pageContext.request.contextPath}/admin/login">Quản trị</a>
    </nav>
</div>
