<%@page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<div class="card shadow mb-3">

  <div class="card-header">
    <a href="${baseURL}companies/${pool.companyId}" class="text-decoration-none link-color">
      <i class="fa fa-building me-2"></i><c:out value="${pool.company.name}"/>
    </a>
  </div>

  <div class="row card-body">
    <div class="col-md-8">
      <h5 class="card-title">
        <a href="${baseURL}products/${pool.id}" class="text-decoration-none link-color">
          <c:out value="${pool.name}"/>
        </a>
      </h5>
      <p class="card-text">
        <small class="text-muted">$<c:out value="${pool.price}"/></small>
      </p>
      <p class="card-text"><c:out value="${pool.description}"/></p>
    </div>

    <div class="col-md-4">
      <img src="${baseURL}images/${pool.imageId}" class="img-fluid min-width-200 min-height-200 rounded" alt="Product Image">
    </div>
  </div>

</div>
