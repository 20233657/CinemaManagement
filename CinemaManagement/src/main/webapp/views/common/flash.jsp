<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${not empty sessionScope.flashMsg}">
  <div class="alert alert-${sessionScope.flashType == 'success' ? 'success' : 'error'}" style="margin-bottom:16px;">${sessionScope.flashMsg}</div>
  <c:remove var="flashMsg" scope="session"/>
  <c:remove var="flashType" scope="session"/>
</c:if>
