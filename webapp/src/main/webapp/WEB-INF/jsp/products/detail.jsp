<%@ page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<!DOCTYPE html>
<html>
<c:set var="title" value="products.detail"/>
<%@ include file="/WEB-INF/jsp/templates/head.jsp" %>
<body>
<div class="container">
  <%@ include file="/WEB-INF/jsp/templates/messages.jsp" %>

  <!-- MODAL: Delete Product -->
  <c:if test="${current_user != null && current_user.company != null && current_user.company.id == product.company.id}">
    <div class="modal fade" id="product_deletion" tabindex="-1" aria-hidden="true">
      <div class="modal-dialog">
        <div class="modal-content">
          <div class="modal-header">
            <h1 class="modal-title fs-5"><spring:message htmlEscape="true" code="delete_product"/></h1>
            <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
          </div>
          <form action="${baseURL}products/${product.id}/delete" method="post">
            <div class="modal-body">
              <div class="alert alert-warning">
                <i class="fa fa-exclamation-triangle me-2"></i><spring:message htmlEscape="true" code="delete_product_confirmation"/>
              </div>
            </div>
            <div class="modal-footer">
              <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">
                <i class="fa fa-close me-2"></i><spring:message htmlEscape="true" code="cancel"/>
              </button>
              <button class="btn btn-danger">
                <i class="fa fa-trash me-2"></i><spring:message htmlEscape="true" code="delete"/>
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </c:if>

  <c:if test="${current_user != null && current_user.company != null && current_user.company.id == product.company.id}">
    <div class="row justify-content-evenly mb-3">
      <div class="col">
        <div class="d-grid shadow">
          <a href="${baseURL}products/${product.id}/edit?nexturl=products/${product.id}" class="btn btn-primary">
            <i class="fa fa-pencil me-2"></i><spring:message htmlEscape="true" code="edit"/>
          </a>
        </div>
      </div>
      <div class="col" <c:if test="${empty product.company.cbu}">title="<spring:message htmlEscape="true" code="cbu_not_empty"/>"</c:if>>
        <div class="d-grid shadow">
          <a href="${baseURL}products/${product.id}/pools/create" class="btn btn-primary button-color <c:if test="${empty product.company.cbu}">disabled</c:if>">
            <i class="fa fa-boxes-stacked me-2"></i><spring:message htmlEscape="true" code="pool.create"/>
          </a>
        </div>
      </div>
      <div class="col">
        <div class="d-grid shadow">
          <button type="button" class="btn btn-danger" data-bs-toggle="modal" data-bs-target="#product_deletion">
            <i class="fa fa-trash me-2"></i><spring:message htmlEscape="true" code="delete"/>
          </button>
        </div>
      </div>
    </div>
  </c:if>

  <div class="row pt-2">
    <div class="col-8">
      <c:if test="${not empty pools.list}">
        <h3>
          <a href="${baseURL}pools?product_id=${product.id}" class="text-decoration-none link-color">
            <spring:message htmlEscape="true" code="hottest_pools"/><i class="fa fa-angle-right ms-2"></i>
          </a>
        </h3>
        <hr class="mt-2">
        <div class="row">
          <c:forEach items="${pools.list}" var="pool">
            <div class="col-lg-4 col-md-6 pb-3 pt-1">
              <c:set var="product_detail" value="${0}"/>
              <%@ include file="/WEB-INF/jsp/templates/pool_card.jsp" %>
            </div>
          </c:forEach>
        </div>
      </c:if>
      <c:if test="${empty pools.list}">
        <div class="empty-state-container flex-grow-1 d-flex flex-column justify-content-center align-items-center">
          <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;" alt="Empty list">
          <span class="aesthetic-text"><spring:message htmlEscape="true" code="no_pools"/></span>
        </div>
      </c:if>
    </div>
    <div class="col-4">
      <div class="card shadow p-0">
        <div class="card-body">
          <div class="row">
            <div class="d-flex justify-content-between mt-1 me-1">
              <h2 class="card-title logo-color"><c:out value="${product.name}"/></h2>
            </div>
            <div class="text-muted mt-2">
              <spring:message htmlEscape="true" code="current_price"/> <fmt:formatNumber value="${product.price}" type="currency"/>
            </div>
            <div class="text-muted">
              <spring:message htmlEscape="true" code="category"/>: <a href="${baseURL}pools?category_id=${product.category.id}" class="link-color text-decoration-none"><spring:message htmlEscape="true" code="category.${product.category.name}"/></a>
            </div>

            <div class="mt-3">
              <a href="${baseURL}companies/${product.company.id}" class="btn btn-light rounded-pill company-pill">
                <c:if test="${product.company.documentId == null}">
                  <img src="${baseURL}media/business.svg" width="30" height="30" class="d-inline-block align-text-top" alt="Company Image">
                </c:if>
                <c:if test="${product.company.documentId != null}">
                  <img src="${baseURL}images/${product.company.documentId}" style="object-fit: cover" alt="logo" width="30" height="30" class="d-inline-block align-text-top rounded-circle p-1">
                </c:if>
                <span class="align-middle fw-bold"><c:out value="${product.company.name}"/></span>
              </a>
            </div>

            <div class="mt-3"><c:out value="${product.description}"/></div>
            <div class="d-none d-md-flex align-items-center justify-content-center mt-4">
              <c:if test="${product.documentId != null}">
                <img src="${baseURL}images/${product.documentId}" class="rounded card-img-bottom" style="height: 200px; object-fit: cover" alt="Company Image">
              </c:if>
              <c:if test="${product.documentId == null}">
                <img src="${baseURL}media/business.svg" class="card-img-bottom" style="height: 200px; object-fit: cover" alt="Company Image">
              </c:if>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>

  <div class="mb-4 mt-4">
    <h2 class="logo-color"><spring:message htmlEscape="true" code="reviews" arguments="${product.name}"/></h2>
    <hr class="mt-2">
  </div>

  <div class="row" id="reviews">
    <div class="col-lg-4 col-md-5">
      <div class="card shadow mb-3">
        <div class="card-header">
          <i class="fa fa-list-check me-2"></i><spring:message htmlEscape="true" code="reviews.summary"/>
        </div>
        <div class="card-body">
          <h5>
            <span class="fw-bold me-1"><spring:message htmlEscape="true" code="reviews.user_rating"/></span>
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
          </h5>

          <p class="card-title">
            <fmt:formatNumber value="${product.rating}" type="number" var="rating" maxFractionDigits="2"/>
            <spring:message htmlEscape="true" code="reviews.total" arguments="${reviews.totalItems} | ${rating}" argumentSeparator="|"/>
          </p>

          <hr class="my-2">

          <div>
            <div class="row align-items-center mb-1">
              <div class="col-1 pe-0 text-end">5</div>
              <div class="col-1 px-0 text-start"><i class="fa fa-star hovered-rating ms-1"></i></div>
              <div class="col-8 px-0">
                <div class="progress">
                  <c:set var="fiveStars" value="${product.fiveStars / reviews.totalItems * 100}"/>
                  <div class="progress-bar bg-primary" role="progressbar" style="width: ${fiveStars}%" aria-valuenow="${fiveStars}" aria-valuemin="0" aria-valuemax="100"></div>
                </div>
              </div>
              <div class="col-2 ps-0 text-center"><c:out value="${product.fiveStars}"/></div>
            </div>
            <div class="row align-items-center mb-1">
              <div class="col-1 pe-0 text-end">4</div>
              <div class="col-1 px-0 text-start"><i class="fa fa-star hovered-rating ms-1"></i></div>
              <div class="col-8 px-0">
                <div class="progress">
                  <c:set var="fourStars" value="${product.fourStars / reviews.totalItems * 100}"/>
                  <div class="progress-bar bg-primary" role="progressbar" style="width: ${fourStars}%" aria-valuenow="${fourStars}" aria-valuemin="0" aria-valuemax="100"></div>
                </div>
              </div>
              <div class="col-2 ps-0 text-center"><c:out value="${product.fourStars}"/></div>
            </div>
            <div class="row align-items-center mb-1">
              <div class="col-1 pe-0 text-end">3</div>
              <div class="col-1 px-0 text-start"><i class="fa fa-star hovered-rating ms-1"></i></div>
              <div class="col-8 px-0">
                <div class="progress">
                  <c:set var="threeStars" value="${product.threeStars / reviews.totalItems * 100}"/>
                  <div class="progress-bar bg-primary" role="progressbar" style="width: ${threeStars}%" aria-valuenow="${threeStars}" aria-valuemin="0" aria-valuemax="100"></div>
                </div>
              </div>
              <div class="col-2 ps-0 text-center"><c:out value="${product.threeStars}"/></div>
            </div>
            <div class="row align-items-center mb-1">
              <div class="col-1 pe-0 text-end">2</div>
              <div class="col-1 px-0 text-start"><i class="fa fa-star hovered-rating ms-1"></i></div>
              <div class="col-8 px-0">
                <div class="progress">
                  <c:set var="twoStars" value="${product.twoStars / reviews.totalItems * 100}"/>
                  <div class="progress-bar bg-primary" role="progressbar" style="width: ${twoStars}%" aria-valuenow="${twoStars}" aria-valuemin="0" aria-valuemax="100"></div>
                </div>
              </div>
              <div class="col-2 ps-0 text-center"><c:out value="${product.twoStars}"/></div>
            </div>
            <div class="row align-items-center">
              <div class="col-1 pe-0 text-end">1</div>
              <div class="col-1 px-0 text-start"><i class="fa fa-star hovered-rating ms-1"></i></div>
              <div class="col-8 px-0">
                <div class="progress">
                  <c:set var="oneStar" value="${product.oneStar / reviews.totalItems * 100}"/>
                  <div class="progress-bar bg-primary" role="progressbar" style="width: ${oneStar}%" aria-valuenow="${oneStar}" aria-valuemin="0" aria-valuemax="100"></div>
                </div>
              </div>
              <div class="col-2 ps-0 text-center"><c:out value="${product.oneStar}"/></div>
            </div>
          </div>

          <c:if test="${user_review != null}">
            <div class="d-grid mt-4">
              <a href="${baseURL}reviews/${user_review.id}/edit" class="btn btn-primary button-color">
                <i class="fa fa-edit me-2"></i><spring:message htmlEscape="true" code="edit_review"/>
              </a>
            </div>
          </c:if>
        </div>
      </div>

      <c:if test="${current_user != null && current_user.company == null && hasInteractedWithProduct && user_review == null}">
        <div class="card shadow mb-3">
          <div class="card-header"><i class="fa fa-star me-2"></i><spring:message htmlEscape="true" code="write_review"/></div>
          <div class="card-body">
            <form:form action="${baseURL}products/${id}/reviews/create" modelAttribute="review_form" method="post" acceptCharset="UTF-8">
              <fieldset>
                <div class="text-center">
                  <div id="star_rating" style="cursor: default">
                    <i class="far fa-xl fa-star" onmouseover="hoverStars(1)" onclick="clickStar(1)"></i>
                    <i class="far fa-xl fa-star" onmouseover="hoverStars(2)" onclick="clickStar(2)"></i>
                    <i class="far fa-xl fa-star" onmouseover="hoverStars(3)" onclick="clickStar(3)"></i>
                    <i class="far fa-xl fa-star" onmouseover="hoverStars(4)" onclick="clickStar(4)"></i>
                    <i class="far fa-xl fa-star" onmouseover="hoverStars(5)" onclick="clickStar(5)"></i>
                  </div>
                  <form:input path="rating" id="rating" type="hidden" required="required"/>
                  <form:errors path="rating" cssClass="text-danger" element="p"/>
                </div>

                <div class="mt-3">
                  <form:label path="description" cssClass="form-label"><spring:message htmlEscape="true" code="description"/></form:label>
                  <div class="input-group">
                    <span class="input-group-text"><i class="fa fa-align-justify"></i></span>
                    <form:textarea path="description" cssClass="form-control" required="required" />
                  </div>
                  <form:errors path="description" cssClass="text-danger" element="p"/>
                </div>

                <div class="mt-4 d-grid">
                  <button class="btn btn-primary button-color">
                    <i class="fa fa-circle-plus me-2"></i><spring:message htmlEscape="true" code="create"/>
                  </button>
                </div>
              </fieldset>
            </form:form>
          </div>
        </div>
      </c:if>
    </div>

    <div class="col-lg-8 col-md-7">
      <c:if test="${empty reviews.list}">
        <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;" alt="Empty list">
      </c:if>
      <c:if test="${not empty reviews.list}">
        <c:forEach items="${reviews.list}" var="review">
          <div class="mb-3">
            <%@ include file="/WEB-INF/jsp/templates/review_card.jsp" %>
          </div>
        </c:forEach>
      </c:if>

      <c:set var="paginator" value="${reviews}" scope="request"/>
      <%@ include file="/WEB-INF/jsp/templates/page_navigator.jsp" %>
    </div>
  </div>
</div>

<script>
    const starContainer = document.querySelector('#star_rating');
    const stars = document.querySelectorAll('#star_rating .fa-star');
    const ratingValueInput = document.getElementById('rating');

    function hoverStars(starNumber) {
        stars.forEach((star, index) => {
            star.classList.toggle('hovered-rating', index < starNumber);
        });
    }

    function clickStar(starNumber) {
      ratingValueInput.value = starNumber;
      stars.forEach((star, index) => {
          if (index < starNumber) star.classList.replace('far', 'fas');
          else star.classList.replace('fas', 'far');
      });
    }

    starContainer.addEventListener('mouseleave', () => {
        stars.forEach((star, index) => {
            if (index >= ratingValueInput.value) star.classList.remove('hovered-rating');
            else star.classList.add('hovered-rating');
        });
    });
</script>
</body>
</html>