<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Bắp nước &amp; quà lưu niệm - Admin</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css?v=glass10">
</head>
<body>
<jsp:include page="/views/common/header.jsp" />
<div class="admin-wrapper">
  <jsp:include page="/views/common/admin_sidebar.jsp" />
  <div class="admin-content">
    <h2 class="section-title">Bắp nước, combo &amp; quà lưu niệm</h2>

    <c:if test="${not empty sessionScope.adminMsg}">
      <div class="alert alert-success"><c:out value="${sessionScope.adminMsg}" /></div>
      <c:remove var="adminMsg" scope="session" />
    </c:if>
    <p style="font-size:13px;color:var(--muted);margin-bottom:12px;">Tồn kho để trống = không giới hạn (bắp, nước). Quà lưu niệm nên nhập số lượng để tránh bán quá hàng có. Bỏ chọn "Đang bán" để ẩn sản phẩm khỏi trang đặt vé.</p>

    <table class="data-table">
      <thead><tr><th></th><th>Tên</th><th>Loại</th><th>Giá (đ)</th><th>Tồn kho</th><th>Đang bán</th><th></th></tr></thead>
      <tbody>
        <c:forEach var="p" items="${products}">
          <tr>
            <td><form method="post" action="${pageContext.request.contextPath}/admin/products" id="pf${p.productId}"></form><img src="<c:url value='${p.image}'/>" style="width:48px;height:48px;object-fit:cover;border-radius:6px;"></td>
            <td>
              <input form="pf${p.productId}" type="hidden" name="productId" value="${p.productId}">
              <input form="pf${p.productId}" type="text" name="name" value="<c:out value='${p.name}' />" required style="width:100%;padding:6px;">
              <input form="pf${p.productId}" type="hidden" name="description" value="<c:out value='${p.description}' />">
            </td>
            <td>
              <select form="pf${p.productId}" name="category" style="padding:6px;">
                <option value="COMBO" ${p.category == 'COMBO' ? 'selected' : ''}>Combo</option>
                <option value="POPCORN" ${p.category == 'POPCORN' ? 'selected' : ''}>Bắp rang</option>
                <option value="DRINK" ${p.category == 'DRINK' ? 'selected' : ''}>Nước uống</option>
                <option value="MERCH" ${p.category == 'MERCH' ? 'selected' : ''}>Quà lưu niệm</option>
              </select>
            </td>
            <td><input form="pf${p.productId}" type="number" name="price" value="${p.price}" min="0" step="1000" required style="width:100px;padding:6px;"></td>
            <td><input form="pf${p.productId}" type="number" name="stock" value="${p.stock}" min="0" placeholder="∞" style="width:80px;padding:6px;"></td>
            <td><input form="pf${p.productId}" type="checkbox" name="active" ${p.active ? 'checked' : ''}></td>
            <td><button form="pf${p.productId}" type="submit" class="btn-red" style="padding:6px 14px;font-size:12px;">Lưu</button></td>
          </tr>
        </c:forEach>
        <tr style="background:rgba(255,120,80,.08);">
          <td><form method="post" action="${pageContext.request.contextPath}/admin/products" id="pfNew"></form>➕</td>
          <td>
            <input form="pfNew" type="text" name="name" placeholder="Tên sản phẩm mới" required style="width:100%;padding:6px;">
            <input form="pfNew" type="text" name="description" placeholder="Mô tả ngắn" style="width:100%;padding:6px;margin-top:4px;">
          </td>
          <td>
            <select form="pfNew" name="category" style="padding:6px;">
              <option value="COMBO">Combo</option><option value="POPCORN">Bắp rang</option>
              <option value="DRINK">Nước uống</option><option value="MERCH">Quà lưu niệm</option>
            </select>
          </td>
          <td><input form="pfNew" type="number" name="price" min="0" step="1000" required style="width:100px;padding:6px;"></td>
          <td><input form="pfNew" type="number" name="stock" min="0" placeholder="∞" style="width:80px;padding:6px;"></td>
          <td><input form="pfNew" type="checkbox" name="active" checked></td>
          <td><button form="pfNew" type="submit" class="btn-red" style="padding:6px 14px;font-size:12px;">Thêm</button></td>
        </tr>
      </tbody>
    </table>
  </div>
</div>
<jsp:include page="/views/common/footer.jsp" />
</body>
</html>
