<%@page contentType="text/html;charset=UTF-8"%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<div class="card shadow mb-3">
  <div class="card-header">
    <a href="${baseURL}companies/${product.companyId}" class="text-decoration-none">
      <i class="fa fa-building me-2"></i><c:out value="${product.company.name}"/>
    </a>
  </div>
  <div class="row g-0">
    <div class="col-md-4">
      <img src="${baseURL}images/${product.imageId}" class="card-img-top rounded-0" style="height: 135px; object-fit: cover" alt="...">
    </div>
    <div class="col-md-8">
      <div class="card-body">
        <h5 class="card-title">
          <a href="${baseURL}products/${product.id}" class="text-decoration-none">
            <c:out value="${product.name}"/>
          </a>
        </h5>
        <p class="card-text"><c:out value="${product.description}"/></p>
        <p class="card-text">
          <small class="text-muted">$<c:out value="${product.price}"/></small>
        </p>
      </div>
    </div>
  </div>
</div>
