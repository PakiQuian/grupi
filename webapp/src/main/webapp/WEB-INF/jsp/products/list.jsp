<%@page contentType="text/html;charset=UTF-8"%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html>
<%@ include file="/templates/head.jsp" %>
<body>
<div class="container">
  <%@ include file="/templates/messages.jsp" %>

  <div class="row">
    <div class="col-lg-4">
      <div class="card shadow mb-3">
        <div class="card-header"><i class="fa fa-bolt me-2"></i><spring:message code="actions"/></div>
        <div class="card-body">
          <div class="d-grid">
            <a class="btn btn-primary button-color" href="${baseURL}products/create"><spring:message code="product.create"/></a>
          </div>
        </div>
      </div>

      <div class="card shadow mb-3">
        <div class="card-header"><i class="fa fa-filter me-2"></i><spring:message code="filters"/></div>
        <div class="card-body">
          <form action="#list">
            <legend class="text-muted border-bottom"><spring:message code="filters.product.name"/></legend>
            <input type="text" name="search" value="<c:out value="${param.search}"/>" class="form-control" placeholder="<spring:message code="product.search.placeholder"/>">

            <legend class="text-muted border-bottom mt-3"><spring:message code="company"/></legend>
            <select name="company_id" class="form-control form-select">
              <option value="" <c:if test="${param.company_id == null}">selected</c:if>>---------</option>
              <c:forEach items="${companies}" var="company">
                <option value="${company.id}" <c:if test="${param.company_id == company.id}">selected</c:if>><c:out value="${company.name}"/></option>
              </c:forEach>
            </select>

            <legend class="text-muted border-bottom mt-3"><spring:message code="category"/></legend>
            <select name="category_id" class="form-control form-select">
              <option value="" <c:if test="${param.company_id == null}">selected</c:if>>---------</option>
              <c:forEach items="${categories}" var="category">
                <option value="${category.id}" <c:if test="${param.category_id == category.id}">selected</c:if>><c:out value="${category.name}"/></option>
              </c:forEach>
            </select>

            <div class="d-grid">
              <button class="btn btn-secondary mt-3"><spring:message code="search"/></button>
              <c:if test="${param.search != null or param.company_id != null or param.category_id != null}">
                <a href="${requestScope['javax.servlet.forward.request_uri']}" class="btn btn-secondary mt-2"><spring:message code="search.clear"/></a>
              </c:if>
            </div>
          </form>
        </div>
      </div>
    </div>

    <div class="col-lg-8">
      <c:if test="${empty products.list}">
        <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;" alt="Empty list">
      </c:if>
      <div class="row" id="list">
        <c:forEach items="${products.list}" var="product">
          <div class="col-sm-6">
            <%@ include file="/templates/product_card.jsp" %>
          </div>
        </c:forEach>
      </div>

      <c:set var="paginator" value="${products}" scope="request" />
      <%@ include file="/templates/page_navigator.jsp" %>
    </div>
  </div>
</div>
</body>
</html>
