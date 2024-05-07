<%@page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html>
<%@ include file="/templates/head.jsp" %>
<body>
<div class="container">
  <div class="row mb-4">
    <script>
        console.log("${categories}");
    </script>
    <c:forEach items="${categories}" var="category">
      <div class="col-2 d-flex flex-column align-items-center">
        <a href="${baseURL}products?category_id=${category.id}" class="btn">
          <div class="card shadow rounded-4 text-center pt-3" style="width: 120px; cursor: pointer">
              <%--              <i class="fa-solid fa-${category.icon} fa-3x"></i>--%>
              <%--              fa-wine-glass fa-tv fa-paw fa-soap fa-hamburger --%>
            <i class="fa-solid fa-bottle-water fa-3x"></i>
            <p class="mt-2"><spring:message code="category.${category.name}"/></p>
          </div>
        </a>
      </div>
    </c:forEach>
  </div>

    <%-- <div class="card shadow mb-4">
        <div class="card-header"><i class="fa fa-users me-2"></i>Ahorar</div>
        <div class="card-body">
            <p class="card-text">
            </p>
        </div>
    </div> --%>

    <div class="row mt-4">
      <c:if test="${empty pools}">
        <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;"
             alt="Empty list">
      </c:if>
      <c:forEach items="${pools}" var="pool">
        <div class="col-lg-3 col-md-4 col-sm-6">
          <%@ include file="/templates/pool_card.jsp" %>
        </div>
      </c:forEach>
    </div>

    <div class="text-center mt-4">
      <small class="text-muted"><a href="https://storyset.com"><spring:message code="storyset"/></a></small>
    </div>
  </div>
</body>
</html>
