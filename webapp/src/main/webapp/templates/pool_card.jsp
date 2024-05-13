<%@page contentType="text/html;charset=UTF-8" %>

<c:set var="percentage" scope="session" value="${pool.requestsCount * 100 / pool.minQuantity}"/>

<div class="card shadow mb-3">

  <div class="card-header">
    <a href="${baseURL}products/${pool.productId}?nexturl=${pool_nexturl}" class="text-decoration-none link-color">
      <i class="fa fa-box me-2"></i><c:out value="${pool.product.name}"/>
    </a>
  </div>

  <div class="row card-body">
    <div class="col-md-6">
      <h5 class="card-title">
        <a href="${baseURL}pools/${pool.id}?nexturl=${pool_nexturl}" class="text-decoration-none link-color">
          <c:if test="${pool.locationId == null || pool.locationId == 1}">
            <spring:message code="pool.no_location"/>
          </c:if>
          <c:if test="${pool.locationId != null && pool.locationId != 1}">
            <spring:message code="pool.location"/> <c:out value="${pool.location.name}"/>
          </c:if>
        </a>
      </h5>

      <p class="card-text">
        <small class="text-muted">$<c:out value="${pool.product.price}"/></small>
      </p>

      <p class="card-text"><spring:message code="category.${pool.product.category.name}"/></p>

      <a href="${baseURL}companies/${pool.product.companyId}?nexturl=${pool_nexturl}" class="text-decoration-none link-color">
        <i class="fa fa-building me-2"></i><c:out value="${pool.product.company.name}"/>
      </a>
    </div>

    <div class="col-md-6 d-flex align-items-center">
      <img src="${baseURL}images/${pool.product.imageId}" class="img-fluid rounded" alt="Product Image">
    </div>
  </div>
  <div class="progress mx-2">
    <div class="progress-bar
                <c:if test="${percentage < 15}">bg-danger</c:if>
                <c:if test="${percentage >= 15 && percentage < 50}">bg-warning</c:if>
                <c:if test="${percentage >= 50}">bg-success</c:if>" role="progressbar" style="width: ${percentage}%;">
    </div>
  </div>
  <p class="text-center text-muted"><c:out value="${pool.requestsCount}"/>/<c:out value="${pool.minQuantity}"/></p>
</div>
