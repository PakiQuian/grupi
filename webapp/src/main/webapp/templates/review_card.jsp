<%@page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<div class="card shadow mb-3">
    <div class="card-header">
            <i class="fa fa-pencil me-2"></i><spring:message code="review_by"/><c:out value="${review.reviewer.firstName}"/>
    </div>

    <div class="row card-body align-items-center">
        <div class="col-md-8">
            <h5 class="card-title">
                <c:if test="${not empty review}">
                <c:set var="rating" value="${review.rating}" />
                <c:forEach var="i" begin="1" end="${rating}" step="1">
                    <i class="fas fa-star star"></i>
                </c:forEach>
                <c:if test="${rating % 1 >= 0.5}">
                    <i class="far fa-star-half-alt star"></i>
                </c:if>
                <c:forEach var="i" begin="1" end="${5-rating}" step="1">
                    <i class="far fa-star star"></i>
                </c:forEach>
                </c:if>
            </h5>

            <p class="card-text text-truncate pb-2"><c:out value="${review.description}"/></p>
        </div>
    </div>

</div>
