<%@ page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html>
<%@ include file="/templates/head.jsp" %>
<body>
<div class="container">
  <div class="scroll-container row mx-2">
    <c:forEach items="${categories}" var="category">
      <c:if test="${category.name != 'Otros'}">
        <div class="col-md-2 col-3 d-flex flex-column align-items-center pt-2 pb-3">
          <a href="${baseURL}pools?category_id=${category.id}" class="btn">
            <div class="card shadow-sm shadow-card rounded-5 text-center pt-4" style="width: 120px; height: 120px; cursor: pointer">
              <div class="d-flex flex-column align-items-center">
                <i class="fa-solid fa-${category.iconName} fa-3x"></i>
                <p class="mt-2"><spring:message code="category.${category.name}"/></p>
              </div>
            </div>
          </a>
        </div>
      </c:if>
    </c:forEach>
  </div>

  <c:set var="pool_nexturl" value="" scope="request"/>
  <div class="mb-4 mt-5">
    <h2>
      <a href="${baseURL}pools" class="text-decoration-none link-color">
        <spring:message code="most_recent_pools"/><i class="fa fa-angle-right ms-2"></i>
      </a>
    </h2>
    <hr class="mt-2">
  </div>
  <div class="row mt-4">
    <c:if test="${empty pools.list}">
      <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;" alt="Empty list">
    </c:if>
    <c:if test="${not empty pools.list}">
      <c:forEach items="${pools.list}" var="pool">
        <div class="col-lg-4 col-sm-6 mb-3">
          <%@ include file="/templates/pool_card.jsp" %>
        </div>
      </c:forEach>
    </c:if>
  </div>
</div>
</body>
</html>
