<%@ page import="ar.edu.itba.paw.models.Company" %><%--
  Created by IntelliJ IDEA.
  User: federico
  Date: 3/30/24
  Time: 3:48 AM
  To change this template use File | Settings | File Templates.
--%>
<!DOCTYPE html>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<html lang="en" xmlns:th="http://www.thymeleaf.org">
<head>
  <meta charset="UTF-8">
  <title>List of Objects</title>
</head>
<body>

<h1>List of Objects</h1>
<c:if test="${not empty products}">
  <c:forEach items="${products}" var="product">
    <button class="ajax-button"
            data-customer-id="1"
            data-product-id="${product.id}">
      <h2><c:out value="${product.name}"></c:out></h2>
      <h3><c:out value="${product.price}"></c:out></h3>
      <h3>From <c:out value="${companies[product.companyId]}"></c:out></h3>
    </button>
  </c:forEach>
</c:if>
</body>

</html>