<%@ page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html>
<c:set var="title" value="reviews.edit"/>
<%@ include file="/WEB-INF/jsp/templates/head.jsp" %>
<body>
<div class="container">
  <div class="row justify-content-center">
    <div class="col-lg-6 col-md-8">

      <a href="${baseURL}products/${review.product.id}#reviews" class="btn btn-link mb-1 text-decoration-none link-color fw-bold">
        <i class="fa fa-angle-left me-2"></i><spring:message htmlEscape="true" code="back"/>
      </a>

      <div class="card shadow rounded-4">
        <div class="card-body">
          <form:form modelAttribute="review_form" method="post" acceptCharset="UTF-8">
            <fieldset>
              <div class="text-center">
                <div id="star_rating" style="cursor: default">
                  <i class="<c:if test="${review.rating >= 1}">fas hovered-rating</c:if><c:if test="${review.rating < 1}">far</c:if> fa-xl fa-star" onmouseover="hoverStars(1)" onclick="clickStar(1)"></i>
                  <i class="<c:if test="${review.rating >= 2}">fas hovered-rating</c:if><c:if test="${review.rating < 2}">far</c:if> fa-xl fa-star" onmouseover="hoverStars(2)" onclick="clickStar(2)"></i>
                  <i class="<c:if test="${review.rating >= 3}">fas hovered-rating</c:if><c:if test="${review.rating < 3}">far</c:if> fa-xl fa-star" onmouseover="hoverStars(3)" onclick="clickStar(3)"></i>
                  <i class="<c:if test="${review.rating >= 4}">fas hovered-rating</c:if><c:if test="${review.rating < 4}">far</c:if> fa-xl fa-star" onmouseover="hoverStars(4)" onclick="clickStar(4)"></i>
                  <i class="<c:if test="${review.rating >= 5}">fas hovered-rating</c:if><c:if test="${review.rating < 5}">far</c:if> fa-xl fa-star" onmouseover="hoverStars(5)" onclick="clickStar(5)"></i>
                </div>
                <form:input path="rating" id="rating" value="${review.rating}" type="hidden" required="required"/>
                <form:errors path="rating" cssClass="text-danger" element="p"/>
              </div>

              <div class="mt-3">
                <form:label path="description" cssClass="form-label"><spring:message htmlEscape="true" code="description"/></form:label>
                <div class="input-group">
                  <span class="input-group-text"><i class="fa fa-align-justify"></i></span>
                  <textarea name="description" id="description" class="form-control" required="required" aria-label="description">${review.description}</textarea>
                </div>
                <form:errors path="description" cssClass="text-danger" element="p"/>
              </div>

              <div class="mt-4 d-grid">
                <button class="btn btn-primary button-color">
                  <i class="fa fa-save me-2"></i><spring:message htmlEscape="true" code="save"/>
                </button>
              </div>
            </fieldset>
          </form:form>
        </div>
      </div>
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
