<%@ page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<!DOCTYPE html>
<html>
<c:set var="title" value="companies.detail"/>
<%@ include file="/WEB-INF/jsp/templates/head.jsp" %>
<body>
<div class="container">
  <%@ include file="/WEB-INF/jsp/templates/messages.jsp" %>
  <div class="mb-4">
    <div class="card shadow p-0">
      <div class="card-header"><i class="fa fa-circle-info me-2"></i><spring:message htmlEscape="true" code="general_information"/></div>
      <div class="card-body">
        <div class="row">
          <div class="table-responsive col-md-8">
            <table class="table table-striped table-borderless mb-0">
              <tbody>
              <tr>
                <th scope="row" style="width: 50%"><spring:message htmlEscape="true" code="name"/></th>
                <td><c:out value="${company.name}"/></td>
              </tr>
              <tr>
                <th scope="row"><spring:message htmlEscape="true" code="address"/></th>
                <td><c:out value="${company.address}"/></td>
              </tr>
              <tr>
                <th scope="row"><spring:message htmlEscape="true" code="email"/></th>
                <td><c:out value="${company.email}"/></td>
              </tr>
              <tr>
                <th scope="row"><spring:message htmlEscape="true" code="phone"/></th>
                <td><c:out value="${company.phone}"/></td>
              </tr>
              <tr>
                <th scope="row"><spring:message htmlEscape="true" code="cbu"/></th>
                <td>
                  <c:if test="${company.cbu == ''}">
                    <span class="text-danger"><spring:message htmlEscape="true" code="not_set"/></span>
                  </c:if>
                  <c:if test="${company.cbu != ''}">
                    <c:out value="${company.cbu}"/>
                  </c:if>
                </td>
              </tr>
              <tr>
                <th scope="row"><spring:message htmlEscape="true" code="total_products"/></th>
                <td><c:out value="${products.totalItems}"/></td>
              </tr>
              </tbody>
            </table>
          </div>
          <div class="d-none d-md-flex align-items-center justify-content-center col-md-4">
            <c:if test="${company.documentId != null}">
              <img src="${baseURL}images/${company.documentId}" class="rounded" style="height: 200px; object-fit: cover" alt="Company Image">
            </c:if>
            <c:if test="${company.documentId == null}">
              <img src="${baseURL}media/business.svg" style="height: 200px; object-fit: cover" alt="Company Image">
            </c:if>
          </div>
        </div>
      </div>
    </div>
  </div>

  <div class="mb-4 mt-5">
    <h2>
      <a href="${baseURL}products?company_id=${company.id}" class="text-decoration-none link-color">
        <spring:message htmlEscape="true" code="company_products" arguments="${company.name}"/><i class="fa fa-angle-right ms-2"></i>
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
          <%@ include file="/WEB-INF/jsp/templates/product_card.jsp" %>
        </div>
      </c:forEach>
    </div>
  </c:if>
</div>
</body>
</html>
