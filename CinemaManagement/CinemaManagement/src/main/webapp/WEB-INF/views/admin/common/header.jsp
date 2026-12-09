<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${not empty pageTitle ? pageTitle : 'Quản trị - CinePlex'}</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/admin.css">
</head>
<body>
<div class="admin-wrapper">
    <div class="sidebar">
        <div class="brand">CINE<span>ADMIN</span></div>
        <a href="${pageContext.request.contextPath}/admin/dashboard" class="${currentMenu == 'dashboard' ? 'active' : ''}">📊 Tổng quan</a>
        <a href="${pageContext.request.contextPath}/admin/phim" class="${currentMenu == 'phim' ? 'active' : ''}">🎬 Quản lý phim</a>
        <a href="${pageContext.request.contextPath}/admin/phong" class="${currentMenu == 'phong' ? 'active' : ''}">🏛️ Phòng chiếu</a>
        <a href="${pageContext.request.contextPath}/admin/lichchieu" class="${currentMenu == 'lichchieu' ? 'active' : ''}">🕒 Lịch chiếu</a>
        <a href="${pageContext.request.contextPath}/admin/ve" class="${currentMenu == 've' ? 'active' : ''}">🎟️ Quản lý vé</a>
        <a href="${pageContext.request.contextPath}/trang-chu" target="_blank">🌐 Xem trang chính</a>
    </div>
    <div class="main-content">
        <div class="topbar">
            <h1>${pageHeading}</h1>
            <div class="user-info">
                Xin chào, <strong>${sessionScope.adminUser.hoTen}</strong>
                <a href="${pageContext.request.contextPath}/admin/logout">Đăng xuất</a>
            </div>
        </div>
