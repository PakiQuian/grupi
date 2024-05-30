<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix = "fmt" uri = "http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<!DOCTYPE html>
<html>
<%@ include file="/templates/head.jsp" %>
<body>
<div class="container">
  <%@ include file="/templates/messages.jsp" %>

  <!-- MODAL: Delete Product -->
  <c:if test="${auth_user != null && auth_user.company != null && auth_user.company.id == product.company.id}">
    <div class="modal fade" id="product_deletion" tabindex="-1" aria-hidden="true">
      <div class="modal-dialog">
        <div class="modal-content">
          <div class="modal-header">
            <h1 class="modal-title fs-5"><spring:message code="delete_product"/></h1>
            <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
          </div>
          <form action="${baseURL}products/${product.id}/delete" method="post">
            <div class="modal-body">
              <div class="alert alert-warning">
                <i class="fa fa-exclamation-triangle me-2"></i><spring:message code="delete_product_confirmation"/>
                <input type="hidden" name="nexturl" value="products/${product.id}"/>
              </div>
            </div>
            <div class="modal-footer">
              <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">
                <i class="fa fa-close me-2"></i><spring:message code="cancel"/>
              </button>
              <button class="btn btn-danger">
                <i class="fa fa-trash me-2"></i><spring:message code="delete"/>
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </c:if>

  <div class="mb-4">
    <div class="card shadow p-0">
      <div class="card-header">
        <div class="row d-flex justify-content-between align-items-center">
          <div class="col-6">
            <i class="fa fa-circle-info me-2"></i><spring:message code="general_information"/>
          </div>
          <c:if test="${auth_user != null && auth_user.company != null && auth_user.company.id == product.company.id}">
            <div class="col-6 text-end">
              <div class="row d-flex justify-content-end align-items-center">
                <div class="col-auto">
                  <a href="${baseURL}products/${product.id}/pools/create" class="btn btn-primary button-color">
                    <i class="fa fa-boxes-stacked me-2"></i><spring:message code="pool.create"/>
                  </a>
                </div>
                <div class="col-auto">
                  <button type="button" class="btn btn-danger" data-bs-toggle="modal" data-bs-target="#product_deletion">
                    <i class="fa fa-trash me-2"></i><spring:message code="delete"/>
                  </button>
                </div>
              </div>
            </div>
          </c:if>
        </div>
      </div>
      <div class="card-body">
        <div class="row">
          <div class="table-responsive col-md-8">
            <table class="table table-striped table-borderless mb-0">
              <tbody>
              <tr>
                <th scope="row" style="width: 50%"><spring:message code="name"/></th>
                <td><c:out value="${product.name}"/></td>
              </tr>
              <tr>
                <th scope="row"><spring:message code="description"/></th>
                <td><c:out value="${product.description}"/></td>
              </tr>
              <tr>
                <th scope="row"><spring:message code="price"/></th>
                <td><fmt:formatNumber value="${product.price}" type="currency"/></td>
              </tr>
              <tr>
                <th scope="row"><spring:message code="company"/></th>
                <td>
                  <a href="${baseURL}companies/${product.company.id}?nexturl=products/${product.id}" class="text-decoration-none link-color">
                    <c:out value="${product.company.name}"/>
                  </a>
                </td>
              </tr>
              <tr>
                <th scope="row"><spring:message code="category"/></th>
                <td><spring:message code="category.${product.category.name}"/></td>
              </tr>
              <tr>
                <th scope="row"><spring:message code="average_rating"/></th>
                <td><c:out value="${product.averageRating}"/></td>
              </tr>
              </tbody>
            </table>
          </div>

          <div class="d-none d-md-flex align-items-center justify-content-center col-md-4">
            <c:if test="${product.imageId != null}">
              <img src="${baseURL}images/${product.imageId}" class="rounded" style="height: 200px; object-fit: cover" alt="Company Image">
            </c:if>
            <c:if test="${product.imageId == null}">
              <img src="${baseURL}media/business.svg" style="height: 200px; object-fit: cover" alt="Company Image">
            </c:if>
          </div>
        </div>
      </div>
    </div>
  </div>

  <c:set var="pool_nexturl" value="product/${product.id}" scope="request"/>

  <div class="mb-4 mt-5">
    <h2>
      <a href="${baseURL}pools?product_id=${product.id}" class="text-decoration-none link-color">
        <spring:message code="product_pools" arguments="${product.name}"/><i class="fa fa-angle-right ms-2"></i>
      </a>
    </h2>
    <hr class="mt-2">
  </div>
  <c:if test="${empty pools.list}">
    <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;" alt="Empty list">
  </c:if>
  <c:if test="${!empty pools.list}">
    <div class="row" id="list">
      <c:forEach items="${pools.list}" var="pool">
        <div class="col-sm-6 col-md-4 mb-3">
          <%@ include file="/templates/pool_card.jsp" %>
        </div>
      </c:forEach>
    </div>
  </c:if>

  <div class="mb-4 mt-5">
    <h2 class="link-color">
      <spring:message code="reviews" arguments="${product.name}"/><i class="fa fa-angle-right ms-2"></i>
    </h2>
    <hr class="mt-2">
  </div>
  <form:form action="${baseURL}reviews/create" modelAttribute="review_form" method="post">
    <fieldset>
      <div class="row">
        <div class="col-md-6 mb-3">

          <div class="mb-3">
            <form:label path="description" cssClass="form-label"><spring:message code="write_review"></spring:message></form:label>
            <div class="input-group">
              <span class="input-group-text"></span>
              <form:input path="description" type="string" cssClass="form-control" required="required"/>
            </div>
            <form:errors path="description" cssClass="text-danger" element="p"/>
          </div>

            <form:input value="${product.id}" path="productId" type="hidden" cssClass="form-control" required="required"/>
            <form:errors path="productId" cssClass="text-danger" element="p"/>

            <form:input value="1" path="rating" type="hidden" cssClass="form-control" required="required"/>
            <form:errors path="rating" cssClass="text-danger" element="p"/>

          <div id="starRating">
            <i class="fas fa-star" data-value="1"></i>
            <i class="far fa-star" data-value="2"></i>
            <i class="far fa-star" data-value="3"></i>
            <i class="far fa-star" data-value="4"></i>
            <i class="far fa-star" data-value="5"></i>
          </div>

          <div class="mt-4 d-grid">
            <button class="btn btn-success">
              <i class="fa fa-circle-plus me-2"></i><spring:message code="create"/>
            </button>
          </div>

    </fieldset>
  </form:form>
  <c:if test="${empty reviews.list}">
    <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;" alt="Empty list">
  </c:if>
  <c:if test="${not empty reviews.list}">
    <div class="row">
      <c:forEach items="${reviews.list}" var="review">
        <div class="col-sm-6 col-md-4">
          <%@ include file="/templates/review_card.jsp" %>
        </div>
      </c:forEach>
    </div>
  </c:if>
</div>
</body>
</html>

<script>
  const stars = document.querySelectorAll('#starRating .fa-star');
  const ratingValueInput = document.getElementById('rating');

  function handleStarHover(event) {
    let hoveredStarValue = parseInt(event.target.dataset.value);
    let past = false;
    stars.forEach(star => {
      if (hoveredStarValue <= 0){
        past = true;
      }
      if (past) {
        star.classList.add("far");
        star.classList.remove("fas");
      } else {
        star.classList.remove("far");
        star.classList.add("fas");
      }
      hoveredStarValue -= 1;
      console.log(hoveredStarValue);
    });
  }

  function handleStarClick(event) {
    const clickedStarValue = parseInt(event.target.dataset.value);
    ratingValueInput.value = clickedStarValue;
    stars.forEach(star => {
      const starValue = parseInt(star.dataset.value);
      star.classList.toggle('checked', starValue <= clickedStarValue);
    });
  }

  stars.forEach(star => {
    star.addEventListener('mouseover', handleStarHover);
  });

  stars.forEach(star => {
    star.addEventListener('click', handleStarClick);
  });
</script>
