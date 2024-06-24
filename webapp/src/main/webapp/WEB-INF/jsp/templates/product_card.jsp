<%@ page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix = "fmt" uri = "http://java.sun.com/jsp/jstl/fmt" %>

<div class="card shadow-sm shadow-card">
  <div class="card-header">
    <c:if test="${my_product == 0}">
      <div class="row justify-content-between">
        <div class="col d-flex align-items-center">
          <h4 class="card-title text-truncate my-1" title="<c:out value="${product.name}"/>">
            <c:out value="${product.name}"/>
          </h4>
        </div>
        <div class="col d-flex justify-content-end w-100">
            <a href="${baseURL}products/${product.id}/edit?nexturl=my_products" class="btn btn-primary mx-1">
              <i class="fa fa-pencil"></i>
            </a>
            <button type="button" class="btn btn-danger mx-1" data-bs-toggle="modal" data-bs-target="#product${product.id}_deletion">
              <i class="fa fa-trash"></i>
            </button>
        </div>
      </div>
    </c:if>
    <c:if test="${my_product != 0}">
      <a href="${baseURL}companies/${product.company.id}" class="text-decoration-none link-color">
        <i class="fa fa-building me-2"></i><c:out value="${product.company.name}"/>
      </a>
    </c:if>
  </div>

  <div class="row card-body align-items-center" onclick="location.href='${baseURL}products/${product.id}'">
    <div class="col-md-8">
      <c:if test="${my_product != 0}">
        <h5 class="card-title text-truncate" title="<c:out value="${product.name}"/>">
          <c:out value="${product.name}"/>
        </h5>
      </c:if>
      <p class="card-text">
        <small class="text-muted"><spring:message htmlEscape="true" code="category.${product.category.name}"/></small>
      </p>

      <p class="card-text"><fmt:formatNumber value="${product.price}" type="currency"/></p>
      <p class="card-text text-truncate" title="<c:out value="${product.description}"/>"><c:out value="${product.description}"/></p>

      <c:if test="${product.rating == 0}">
        <div class="pb-2">
          <span class="text-muted"><spring:message htmlEscape="true" code="no_reviews"/></span>
        </div>
      </c:if>
      <c:if test="${product.rating > 0}">
        <div class="pb-2" title="<fmt:formatNumber value="${product.rating}" maxFractionDigits="2"/>">
          <fmt:formatNumber value="${product.rating - (product.rating % 1)}" type="number" var="rating"/>
          <c:forEach var="i" begin="1" end="${rating}" step="1">
            <i class="fas fa-star hovered-rating"></i>
          </c:forEach>
          <c:if test="${product.rating % 1 >= 0.5}">
            <i class="far fa-star-half-alt hovered-rating"></i>
            <c:forEach var="i" begin="1" end="${5 - rating - 1}" step="1">
              <i class="far fa-star hovered-rating"></i>
            </c:forEach>
          </c:if>
          <c:if test="${product.rating % 1 < 0.5}">
            <c:forEach var="i" begin="1" end="${5 - rating}" step="1">
              <i class="far fa-star hovered-rating"></i>
            </c:forEach>
          </c:if>
          (<c:out value="${product.reviews.size()}"/>)
        </div>
      </c:if>
    </div>

    <div class="col-md-4">
      <img src="${baseURL}images/${product.documentId}" class="card-img-bottom rounded" style="height: 150px; object-fit: cover" alt="Product Image">
    </div>
  </div>

</div>
