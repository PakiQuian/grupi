<%@ page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html>
<%@ include file="/WEB-INF/jsp/templates/head.jsp" %>
<body>
<div class="container">
  <form action="${baseURL}pools">
    <div class="row justify-content-center mb-4">
      <div class="col-xl-4 col-lg-6 col-12">
        <div class="text-center">
          <div class="input-group shadow-sm rounded-2">
            <input type="text" placeholder="<spring:message htmlEscape="true" code="product.search.placeholder"/>" name="search" class="form-control" aria-label="search" value="<c:out value="${param.search}"/>">
            <button class="btn btn-primary button-color"><i class="fa fa-search"></i></button>
          </div>
        </div>
      </div>
    </div>
  </form>

  <div class="scroll-container row mx-2">
    <c:forEach items="${categories}" var="category">
      <c:if test="${category.name != 'Otros'}">
        <div class="col-md-2 col-3 d-flex flex-column align-items-center pt-2 pb-3">
          <a href="${baseURL}pools?category_id=${category.id}" class="btn">
            <div class="card shadow-sm shadow-card rounded-5 text-center pt-4" style="width: 120px; height: 120px; cursor: pointer">
              <div class="d-flex flex-column align-items-center">
                <i class="fa-solid fa-${category.iconName} fa-3x"></i>
                <p class="mt-2"><spring:message htmlEscape="true" code="category.${category.name}"/></p>
              </div>
            </div>
          </a>
        </div>
      </c:if>
    </c:forEach>
  </div>

  <div class="my-3">
    <h2>
      <a href="${baseURL}pools" class="text-decoration-none link-color">
        <spring:message htmlEscape="true" code="hottest_pools"/><i class="fa fa-angle-right ms-2"></i>
      </a>
    </h2>
    <hr class="mt-2">
  </div>
  <c:if test="${empty pools.list}">
    <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;" alt="Empty list">
  </c:if>
  <c:if test="${not empty pools.list}">
    <div class="scroll-container row">
      <c:forEach items="${pools.list}" var="pool">
        <div class="col-lg-4 col-md-6 pb-3 pt-2">
          <%@ include file="/WEB-INF/jsp/templates/pool_card.jsp" %>
        </div>
      </c:forEach>
    </div>
  </c:if>

  <c:if test="${not empty poolsNear.list}">
    <div class="mt-4">
      <h2>
        <a href="${baseURL}pools?location_id=${current_user.location.id}" class="text-decoration-none link-color">
          <spring:message htmlEscape="true" code="pools_near_you"/><i class="fa fa-angle-right ms-2"></i>
        </a>
      </h2>
      <hr class="mt-2">
    </div>
    <div class="scroll-container row">
      <c:forEach items="${poolsNear.list}" var="pool">
        <div class="col-lg-4 col-md-6 pb-3 pt-2">
          <%@ include file="/WEB-INF/jsp/templates/pool_card.jsp" %>
        </div>
      </c:forEach>
    </div>
  </c:if>
</div>
</body>
</html>
