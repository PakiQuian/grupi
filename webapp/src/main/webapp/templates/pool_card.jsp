<%@page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix = "fmt" uri = "http://java.sun.com/jsp/jstl/fmt" %>

<c:set var="percentage" scope="session" value="${pool.productsRequestedCount * 100 / pool.minQuantity}"/>

<div class="card shadow-sm shadow-card">
  <div class="card-header">
    <a href="${baseURL}products/${pool.product.id}?nexturl=${pool_nexturl}" class="text-decoration-none link-color">
      <div class="d-flex-inline">
      <i class="fa fa-box me-2"></i><c:out value="${pool.product.name} "/>
      <c:set var="rating" value="${pool.product.averageRating}" />
      <c:forEach var="i" begin="1" end="${rating}" step="1">
        <i class="fas fa-star fa-xs star"></i>
      </c:forEach>
      <c:if test="${rating % 1 >= 0.5}">
        <i class="far fa-star-half-alt fa-xs star"></i>
      </c:if>
        <c:forEach var="i" begin="1" end="${5-rating}" step="1">
          <i class="far fa-star fa-xs star"></i>
        </c:forEach>
      </div>
    </a>
  </div>

  <div class="card-body" onclick="location.href='${baseURL}pools/${pool.id}'">
    <div class="row">
      <div class="col-md-8">
        <h5 class="card-title">
          <c:if test="${pool.location.id == null || pool.location.id == 1}">
            <spring:message code="pool.no_location"/>
          </c:if>
          <c:if test="${pool.location.id != null && pool.location.id != 1}">
            <spring:message code="pool.location"/> <c:out value="${pool.location.name}"/>
          </c:if>
        </h5>

        <p class="card-text">
          <small class="text-muted"><fmt:formatNumber value="${pool.product.price}" type="currency"/></small>
        </p>

        <p class="card-text"><spring:message code="category.${pool.product.category.name}"/></p>

        <a href="${baseURL}companies/${pool.product.company.id}?nexturl=${pool_nexturl}"
           class="text-decoration-none link-color">
          <i class="fa fa-building me-2"></i><c:out value="${pool.product.company.name}"/>
        </a>
        <c:if test="${my_request == 0}">
          <hr>
          <p class="card-text"><spring:message code="products_requested" arguments="${request.quantity}"/></p>
          <p class="card-text"><spring:message code="total"/>: <fmt:formatNumber value="${pool.product.price * request.quantity}" type="currency"/></p>
          <c:if test="${pool.status == 'CANCELLED'}">
            <p class="text-danger fw-bold" style="text-transform: uppercase"><spring:message code="status.cancelled"/></p>
          </c:if>
          <c:if test="${pool.status != 'CANCELLED'}">
            <c:if test="${pool.status == 'FINISHED'}">
              <p class="text-success fw-bold" style="text-transform: uppercase"><spring:message code="status.finished"/></p>
            </c:if>
            <c:if test="${pool.status != 'FINISHED'}">
              <c:if test="${pool.productsRequestedCount < pool.minQuantity}">
                <p class="fw-bold" style="text-transform: uppercase"><spring:message code="status.waiting"/></p>
              </c:if>
              <c:if test="${pool.productsRequestedCount >= pool.minQuantity && request.status != 'DELIVERED'}">
                <p class="text-warning fw-bold" style="text-transform: uppercase"><spring:message code="status.delivering"/></p>
              </c:if>
              <c:if test="${pool.productsRequestedCount >= pool.minQuantity && request.status == 'DELIVERED'}">
                <p class="text-info fw-bold" style="text-transform: uppercase"><spring:message code="status.delivered"/></p>
              </c:if>
            </c:if>
          </c:if>
        </c:if>
      </div>

      <div class="col-md-4 d-flex align-items-center">
        <img src="${baseURL}images/${pool.product.imageId}" class="card-img-bottom rounded" style="height: 150px; object-fit: cover" alt="Product Image">
      </div>
    </div>

    <div class="mt-2">
      <div class="progress">
        <div class="progress-bar
                  <c:if test="${percentage < 15}">bg-danger</c:if>
                  <c:if test="${percentage >= 15 && percentage < 50}">bg-warning</c:if>
                  <c:if test="${percentage >= 50}">bg-success</c:if>" role="progressbar" style="width: ${percentage}%;">
        </div>
      </div>
      <p class="text-center text-muted mb-0"><c:out value="${pool.productsRequestedCount}"/>/<c:out value="${pool.minQuantity}"/></p>
    </div>
  </div>
</div>
