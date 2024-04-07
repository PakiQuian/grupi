<!DOCTYPE html>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<html lang="en" xmlns:th="http://www.thymeleaf.org">
<%@ include file="/templates/head.jsp" %>
<body>
<h1>List of Objects</h1>
<c:if test="${not empty pools}">
  <c:forEach items="${pools}" var="pool">
    <button class="ajax-button"
            data-customer-id="1"
            data-pool-id="${pool.id}">
      <h2>Product: <c:out value="${products[pool.productId]}"/></h2>
      <h3>Min Quantity: < value="${pool.minQuantity}"/></h3>
    </button>
  </c:forEach>
</c:if>
</body>

</html>