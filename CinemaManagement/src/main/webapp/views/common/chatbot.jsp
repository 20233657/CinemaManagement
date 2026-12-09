<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Chatbot hỗ trợ khách: chỉ hiện cho khách vãng lai và tài khoản khách hàng (ẩn với nhân viên / quản trị) --%>
<c:if test="${empty sessionScope.user or sessionScope.user.role == 'CUSTOMER'}">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/chatbot.css?v=1">
  <div id="cb-root" data-ctx="${pageContext.request.contextPath}"></div>
  <script src="${pageContext.request.contextPath}/assets/js/chatbot.js?v=3" defer></script>
</c:if>
