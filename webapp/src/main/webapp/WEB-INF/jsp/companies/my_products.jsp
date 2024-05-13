<%@page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html>
<%@ include file="/templates/head.jsp" %>
<body>
<div class="container">
  <%@ include file="/templates/messages.jsp" %>

  <div class="row d-flex justify-content-between">
    <div class="col-8">
      <h2><spring:message code="company_products" arguments="${auth_user.company.name}"/></h2>
    </div>
    <div class="col-4 d-flex justify-content-end align-items-center">
      <a class="btn btn-primary button-color" href="${baseURL}products/create"><i
        class="fa fa-circle-plus me-2"></i><spring:message code="product.create"/></a>
    </div>
  </div>

  <hr class="mt-2"/>

  <div class="col-lg-12">
    <c:if test="${empty products.list}">
      <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;"
           alt="Empty list">
    </c:if>
    <c:if test="${not empty products.list}">
      <!-- TODO: Funcionalidad de delete-->
      <div class="accordion shadow">
        <c:forEach items="${products.list}" var="product">
          <div class="accordion-item">
            <h2 class="accordion-header" id="panelsStayOpen-heading${product.id}">
              <button class="accordion-button collapsed" type="button" data-bs-toggle="collapse"
                      data-bs-target="#panelsStayOpen-collapse${product.id}">
                <i class="fa fa-box logo-color me-2"></i><c:out value="${product.name}"/>
              </button>
            </h2>
            <div id="panelsStayOpen-collapse${product.id}" class="accordion-collapse collapse">
              <div class="accordion-body">

                <div class="row d-flex justify-content-between align-items-center">
                  <div class="col-2">
                    <a href="${baseURL}products/${product.id}" class="btn btn-primary d-block mb-2 w-100 shadow">
                      <i class="fa fa-align-justify me-2"></i><spring:message code="details"/>
                    </a>
                    <a href="${baseURL}products/${product.id}/edit"
                       class="btn btn-primary button-color d-block mb-2 w-100 shadow"><i
                      class="fa fa-pencil me-2"></i><spring:message
                      code="edit"/></a>
                    <button class="btn btn-danger w-100 shadow"><i class="fa fa-trash me-2"></i><spring:message
                      code="delete"/></button>
                  </div>

                  <div class="col-4">
                    <c:out value="${product.description}"/>
                  </div>

                  <div class="col-2 text-center"><spring:message code="price"/>: $<c:out
                    value="${product.price}"/></div>

                    <%--                  <div class="col-1 text-center">--%>
                    <%--                    <spring:message code="active_pools" arguments="${product.price}"/>--%>
                    <%--                  </div>--%>

                  <div class="col-4 d-none d-md-block text-center">
                    <img src="${baseURL}images/${product.imageId}" class="img-fluid rounded" style="max-height: 200px; "
                         alt="Product Image"/>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </c:forEach>
      </div>
    </c:if>

    <c:set var="paginator" value="${products}" scope="request"/>
    <%@ include file="/templates/page_navigator.jsp" %>
  </div>
</div>
</body>
</html>
