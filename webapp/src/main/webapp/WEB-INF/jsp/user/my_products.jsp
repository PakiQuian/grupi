<%@ page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix = "fmt" uri = "http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html>
<c:set var="title" value="user.my_products"/>
<%@ include file="/WEB-INF/jsp/templates/head.jsp" %>
<body>
<div class="container">
  <%@ include file="/WEB-INF/jsp/templates/messages.jsp" %>

  <form>
    <div class="row justify-content-between mb-4">
      <div class="col-3 d-flex justify-content-center"></div>

      <div class="col-5">
        <div class="text-center">
          <div class="input-group shadow-sm rounded-2">
            <input type="text" placeholder="<spring:message htmlEscape="true" code="product.search.placeholder"/>" name="search" class="form-control" aria-label="search" value="<c:out value="${param.search}"/>">
            <button class="btn btn-primary button-color"><i class="fa fa-search"></i></button>
            <c:if test="${param.search != null || param.status != null || param.order_by != null || param.desc != null}">
              <a href="${requestScope['javax.servlet.forward.request_uri']}" title="<spring:message htmlEscape="true" code="remove_filters"/>" class="btn btn-danger"><i class="fa fa-broom"></i></a>
            </c:if>
          </div>
        </div>
      </div>
      <div class="col-3 text-center">
        <a class="btn btn-primary button-color shadow-sm" href="${baseURL}products/create">
          <i class="fa fa-circle-plus me-2"></i><spring:message htmlEscape="true" code="product.create"/>
        </a>
      </div>
    </div>
  </form>

  <div class="col-lg-12">
    <div class="d-flex justify-content-end mb-3">
      <div class="dropdown">
        <div class="filter-toggle rounded-pill py-1 px-3" data-bs-toggle="dropdown" aria-expanded="false">
          <i class="fa fa-filter me-2"></i><span class="fw-bold me-1"><spring:message htmlEscape="true" code="order_by"/>:</span>
          <c:if test="${param.order_by == 'name' && (param.desc == null || param.desc == false)}">
            <i class="fa fa-arrow-down-a-z me-1"></i><spring:message htmlEscape="true" code="name"/> (<spring:message htmlEscape="true" code="asc"/>)
          </c:if>
          <c:if test="${param.order_by == 'name' && param.desc == true}">
            <i class="fa fa-arrow-down-z-a me-1"></i><spring:message htmlEscape="true" code="name"/> (<spring:message htmlEscape="true" code="desc"/>)
          </c:if>
          <c:if test="${(param.order_by == null || param.order_by == 'price') && (param.desc == null || param.desc == false)}">
            <i class="fa fa-arrow-down-1-9 me-1"></i><spring:message htmlEscape="true" code="price"/> (<spring:message htmlEscape="true" code="asc"/>)
          </c:if>
          <c:if test="${param.order_by == 'price' && param.desc == true}">
            <i class="fa fa-arrow-down-9-1 me-1"></i><spring:message htmlEscape="true" code="price"/> (<spring:message htmlEscape="true" code="desc"/>)
          </c:if>
          <c:if test="${param.order_by == 'rating' && (param.desc == null || param.desc == false)}">
            <i class="fa fa-arrow-down-short-wide me-1"></i><spring:message htmlEscape="true" code="rating"/> (<spring:message htmlEscape="true" code="asc"/>)
          </c:if>
          <c:if test="${param.order_by == 'rating' && param.desc == true}">
            <i class="fa fa-arrow-down-wide-short me-1"></i><spring:message htmlEscape="true" code="rating"/> (<spring:message htmlEscape="true" code="desc"/>)
          </c:if>
        </div>
        <ul class="dropdown-menu dropdown-menu-end shadow">
          <li>
            <a class="dropdown-item <c:if test="${param.order_by == 'name' && (param.desc == null || param.desc == false)}">active</c:if>" href="<c:out value="${url_without_order_param}"/>order_by=name">
              <i class="fa fa-arrow-down-a-z me-2"></i><spring:message htmlEscape="true" code="name"/> (<spring:message htmlEscape="true" code="asc"/>)
            </a>
          </li>
          <li>
            <a class="dropdown-item <c:if test="${param.order_by == 'name' && param.desc == true}">active</c:if>" href="<c:out value="${url_without_order_param}"/>order_by=name&desc=true">
              <i class="fa fa-arrow-down-z-a me-2"></i><spring:message htmlEscape="true" code="name"/> (<spring:message htmlEscape="true" code="desc"/>)
            </a>
          </li>
          <li>
            <a class="dropdown-item <c:if test="${(param.order_by == null || param.order_by == 'price') && (param.desc == null || param.desc == false)}">active</c:if>" href="<c:out value="${url_without_order_param}"/>order_by=price">
              <i class="fa fa-arrow-down-1-9 me-2"></i><spring:message htmlEscape="true" code="price"/> (<spring:message htmlEscape="true" code="asc"/>)
            </a>
          </li>
          <li>
            <a class="dropdown-item <c:if test="${param.order_by == 'price' && param.desc == true}">active</c:if>" href="<c:out value="${url_without_order_param}"/>order_by=price&desc=true">
              <i class="fa fa-arrow-down-9-1 me-2"></i><spring:message htmlEscape="true" code="price"/> (<spring:message htmlEscape="true" code="desc"/>)
            </a>
          </li>
          <li>
            <a class="dropdown-item <c:if test="${param.order_by == 'rating' && (param.desc == null || param.desc == false)}">active</c:if>" href="<c:out value="${url_without_order_param}"/>order_by=rating">
              <i class="fa fa-arrow-down-short-wide me-2"></i><spring:message htmlEscape="true" code="rating"/> (<spring:message htmlEscape="true" code="asc"/>)
            </a>
          </li>
          <li>
            <a class="dropdown-item <c:if test="${param.order_by == 'rating' && param.desc == true}">active</c:if>" href="<c:out value="${url_without_order_param}"/>order_by=rating&desc=true">
              <i class="fa fa-arrow-down-wide-short me-2"></i><spring:message htmlEscape="true" code="rating"/> (<spring:message htmlEscape="true" code="desc"/>)
            </a>
          </li>
        </ul>
      </div>
    </div>

    <c:if test="${empty products.list}">
      <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;" alt="Empty list">
    </c:if>
    <c:if test="${not empty products.list}">
      <div class="row">
        <c:forEach items="${products.list}" var="product">

          <%-- MODAL: Delete product --%>
          <div class="modal fade" id="product${product.id}_deletion" tabindex="-1" aria-hidden="true">
            <div class="modal-dialog">
              <div class="modal-content">
                <div class="modal-header">
                  <h1 class="modal-title fs-5"><spring:message htmlEscape="true" code="delete_product"/></h1>
                  <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                </div>
                <form action="${baseURL}products/${product.id}/delete" method="post">
                  <div class="modal-body">
                    <div class="alert alert-warning">
                      <i class="fa fa-exclamation-triangle me-2"></i><spring:message htmlEscape="true" code="delete_product_confirmation"/>
                    </div>
                  </div>
                  <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">
                      <i class="fa fa-close me-2"></i><spring:message htmlEscape="true" code="back"/>
                    </button>
                    <button class="btn btn-danger">
                      <i class="fa fa-trash me-2"></i><spring:message htmlEscape="true" code="cancel"/>
                    </button>
                  </div>
                </form>
              </div>
            </div>
          </div>

          <div class="col-sm-6 mb-3">
            <c:set var="my_product" value="${0}"/>
            <%@ include file="/WEB-INF/jsp/templates/product_card.jsp" %>
          </div>

        </c:forEach>
      </div>
    </c:if>

    <c:set var="paginator" value="${products}" scope="request"/>
    <%@ include file="/WEB-INF/jsp/templates/page_navigator.jsp" %>
  </div>
</div>
</body>
</html>
