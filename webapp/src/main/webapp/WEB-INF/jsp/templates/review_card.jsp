<%@ page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<div class="card shadow mb-3">
  <div class="card-body">
    <h5 class="mb-2">
      <span class="fw-bold"><spring:message code="review_by"/>:</span> <c:out value="${review.reviewer.displayName}"/>
    </h5>

    <div class="mb-2">
      <span class="fw-bold me-1"><spring:message code="rating"/>:</span>
      <c:forEach var="i" begin="1" end="${review.rating}" step="1">
        <i class="fas fa-star star hovered-rating"></i>
      </c:forEach>
      <c:forEach var="i" begin="1" end="${5 - review.rating}" step="1">
        <i class="far fa-star star hovered-rating"></i>
      </c:forEach>
    </div>

    <div class="mb-2">
      <span class="fw-bold me-1"><spring:message code="created_at"/>:</span> <c:out value="${review.createdAt.toLocaleString()}"/>
    </div>

    <div class="mt-3">
      <p class="card-text"><c:out value="${review.description}"/></p>
    </div>
  </div>
</div>
