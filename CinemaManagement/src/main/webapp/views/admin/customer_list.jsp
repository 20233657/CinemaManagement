<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Quản lý khách hàng - Admin</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css?v=glass10">
</head>
<body>
<jsp:include page="/views/common/header.jsp" />

<div class="admin-wrapper">
  <jsp:include page="/views/common/admin_sidebar.jsp" />

  <div class="admin-content">
    <h2 class="section-title">Quản lý khách hàng</h2>

    <table class="data-table">
      <thead>
        <tr><th>Họ tên</th><th>Tên đăng nhập</th><th>Email</th><th>SĐT</th><th>Trạng thái</th><th>Thao tác</th></tr>
      </thead>
      <tbody>
        <c:forEach var="u" items="${customers}">
          <tr>
            <td>${u.fullName}</td>
            <td>${u.username}</td>
            <td>${u.email}</td>
            <td>${u.phone}</td>
            <td><span class="status-pill status-${fn:toLowerCase(u.status)}">${u.status}</span></td>
            <td>
              <a href="${pageContext.request.contextPath}/admin/customers?action=toggle&id=${u.userId}&status=${u.status}"
                 class="btn-outline" style="padding:6px 14px;font-size:12px;"
                 onclick="return confirm('${u.status == 'ACTIVE' ? 'Khóa' : 'Mở khóa'} tài khoản này?');">
                ${u.status == 'ACTIVE' ? 'Khóa' : 'Mở khóa'}
              </a>
            </td>
          </tr>
        </c:forEach>
        <c:if test="${empty customers}">
          <tr><td colspan="6" class="empty-state">Chưa có khách hàng nào.</td></tr>
        </c:if>
      </tbody>
    </table>
  </div>
</div>

<jsp:include page="/views/common/footer.jsp" />
</body>
</html>
