<%@page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix = "fmt" uri = "http://java.sun.com/jsp/jstl/fmt" %>

<div class="card shadow-sm shadow-card">
  <div class="card-header">
    <a href="${baseURL}companies/${product.company.id}" class="text-decoration-none link-color">
      <i class="fa fa-building me-2"></i><c:out value="${product.company.name}"/>
    </a>
  </div>

  <div class="row card-body align-items-center" onclick="location.href='${baseURL}products/${product.id}'">
    <div class="col-md-8">
      <h5 class="card-title"><c:out value="${product.name}"/></h5>
      <p class="card-text">
        <small class="text-muted"><spring:message code="category.${product.category.name}"/></small>
      </p>

      <p class="card-text"><fmt:formatNumber value="${product.price}" type="currency"/></p>
      <p class="card-text text-truncate pb-2"><c:out value="${product.description}"/></p>
      <h5 class="card-title">
        <c:set var="rating" value="${product.averageRating}" />
        <c:forEach var="i" begin="1" end="${rating}" step="1">
          <i class="fas fa-star fa-xs star"></i>
        </c:forEach>
        <c:if test="${rating % 1 >= 0.5}">
          <i class="far fa-star-half-alt fa-xs star"></i>
        </c:if>
        <c:forEach var="i" begin="1" end="${5-rating}" step="1">
          <i class="far fa-star fa-xs star"></i>
        </c:forEach>
      </h5>
    </div>

    <div class="col-md-4">
      <img src="${baseURL}images/${product.imageId}" class="card-img-bottom rounded" style="height: 150px; object-fit: cover" alt="Product Image">
    </div>
  </div>

</div>
