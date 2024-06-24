<%@ page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<div class="card shadow mb-3">
  <div class="card-body">
    <h5 class="d-flex justify-content-between mb-2">
      <div class="fw-bold">
        <spring:message htmlEscape="true" code="review_by" arguments="${review.reviewer.displayName}" argumentSeparator="^"/>
      </div>
      <c:if test="${review.id == user_review.id}">
        <a href="<c:url value="/reviews/${review.id}/edit"/>" class="btn btn-success"><i class="fas fa-edit"></i></a>
      </c:if>
    </h5>

    <div class="mb-2">
      <span class="fw-bold me-1"><spring:message htmlEscape="true" code="rating"/>:</span>
      <c:forEach var="i" begin="1" end="${review.rating}" step="1">
        <i class="fas fa-star star hovered-rating"></i>
      </c:forEach>
      <c:forEach var="i" begin="1" end="${5 - review.rating}" step="1">
        <i class="far fa-star star hovered-rating"></i>
      </c:forEach>
    </div>

    <div class="mb-2">
      <span class="fw-bold me-1"><spring:message htmlEscape="true" code="created_at"/>:</span> <fmt:formatDate type="both" timeStyle="short" value="${review.createdAt}"/>
    </div>

    <div class="mt-3">
      <p class="card-text"><c:out value="${review.description}"/></p>
    </div>
  </div>
</div>
