<%@page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<!DOCTYPE html>
<html>
<%@ include file="/templates/head.jsp" %>
<body>
<div class="container">
  <%@ include file="/templates/messages.jsp" %>
  <div class="mb-4">
    <div class="card shadow p-0">
      <div class="card-header"><i class="fa fa-circle-info me-2"></i><spring:message code="general_information"/></div>
      <div class="card-body">
        <div class="row">
          <div class="table-responsive col-md-8">
            <table class="table table-striped table-borderless mb-0">
              <tbody>
              <tr>
                <th scope="row" style="width: 50%"><spring:message code="name"/></th>
                <td><c:out value="${company.name}"/></td>
              </tr>
              <tr>
                <th scope="row"><spring:message code="address"/></th>
                <td><c:out value="${company.address}"/></td>
              </tr>
              <tr>
                <th scope="row"><spring:message code="email"/></th>
                <td><c:out value="${company.email}"/></td>
              </tr>
              <tr>
                <th scope="row"><spring:message code="phone"/></th>
                <td><c:out value="${company.phone}"/></td>
              </tr>
              <tr>
                <th scope="row"><spring:message code="total_products"/></th>
                <td><c:out value="${products.totalItems}"/></td>
              </tr>
              <tr>
                <th scope="row"><spring:message code="average_rating"/></th>
                <td><c:out value="${company.averageRating}"/></td>
              </tr>
              </tbody>
            </table>
          </div>
          <div class="d-none d-md-flex align-items-center justify-content-center col-md-4">
            <c:if test="${company.imageId != null}">
              <img src="${baseURL}images/${company.imageId}" class="rounded" style="height: 200px; object-fit: cover" alt="Company Image">
            </c:if>
            <c:if test="${company.imageId == null}">
              <img src="${baseURL}media/business.svg" style="height: 200px; object-fit: cover" alt="Company Image">
            </c:if>
          </div>
        </div>
      </div>
    </div>
  </div>

  <c:set var="pool_nexturl" value="companies/${company.id}" scope="request"/>

  <div class="mb-4 mt-5">
    <h2>
      <a href="${baseURL}products?company_id=${company.id}" class="text-decoration-none link-color">
        <spring:message code="company_products" arguments="${company.name}"/><i class="fa fa-angle-right ms-2"></i>
      </a>
    </h2>
    <hr class="mt-2">
  </div>
  <c:if test="${empty products.list}">
    <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;" alt="Empty list">
  </c:if>
  <c:if test="${not empty products.list}">
    <div class="row">
      <c:forEach items="${products.list}" var="product">
        <div class="col-sm-6 col-md-4 mb-3">
          <%@ include file="/templates/product_card.jsp" %>
        </div>
      </c:forEach>
    </div>
  </c:if>


  <div class="mb-4 mt-5">
    <h2 class="link-color">
        <spring:message code="company_reviews" arguments="${company.name}"/><i class="fa fa-angle-right ms-2"></i>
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

              <form:input value="${company.id}" path="companyId" type="hidden" cssClass="form-control" required="required"/>
              <form:errors path="companyId" cssClass="text-danger" element="p"/>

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