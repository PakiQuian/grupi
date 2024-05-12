<%@page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<div class="card shadow mb-3">

  <div class="card-header">
    <a href="${baseURL}companies/${product.companyId}" class="text-decoration-none link-color">
      <i class="fa fa-building me-2"></i><c:out value="${product.company.name}"/>
    </a>
  </div>

  <div class="row card-body">
    <div class="col-md-8">
      <h5 class="card-title">
        <a href="${baseURL}products/${product.id}" class="text-decoration-none link-color">
          <c:out value="${product.name}"/>
        </a>
      </h5>
      <p class="card-text">
        <small class="text-muted">$<c:out value="${product.price}"/></small>
      </p>
      <p class="card-text"><spring:message code="category.${product.category.name}"/></p>
      <p class="card-text"><c:out value="${product.description}"/></p>
    </div>

    <div class="col-md-4">
      <img src="${baseURL}images/${product.imageId}" class="img-fluid min-width-200 min-height-200 rounded" alt="Product Image">
    </div>
  </div>

</div>
