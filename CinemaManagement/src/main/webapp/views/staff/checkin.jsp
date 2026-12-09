<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Soát vé</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css?v=glass10">
</head>
<body>
<jsp:include page="/views/common/header.jsp" />
<div class="admin-wrapper">
  <jsp:include page="/views/common/staff_sidebar.jsp" />
  <div class="admin-content">
    <h2 class="section-title">Soát vé tại cửa phòng chiếu</h2>
    <div class="panel" style="max-width:640px;">
      <form method="post" action="${pageContext.request.contextPath}/staff/checkin" style="display:flex;gap:10px;">
        <input type="text" name="code" id="code" autofocus autocomplete="off" required
               placeholder="Quét mã QR hoặc nhập mã vé (VD: CDA000123-A5) rồi Enter"
               style="flex:1;padding:13px 16px;font-size:16px;">
        <button type="submit" class="btn-red" style="padding:10px 22px;">Soát</button>
      </form>
      <p style="font-size:12.5px;color:var(--muted);margin-top:8px;">Máy quét mã vạch/QR hoạt động như bàn phím: bấm vào ô nhập, quét là tự gửi. Cho vào cửa sớm tối đa 45 phút trước giờ chiếu.</p>

      <c:if test="${not empty result}">
        <div class="checkin-result ${result.ok ? 'ok' : 'bad'}">
          <div class="checkin-title"><c:out value="${result.message}" /></div>
          <div><c:out value="${result.detail}" /></div>
        </div>
      </c:if>
    </div>
  </div>
</div>
<jsp:include page="/views/common/footer.jsp" />
<script>document.getElementById('code').focus(); document.getElementById('code').select();</script>
</body>
</html>
