<%@ page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html>
<c:set var="title" value="user.my_requests"/>
<%@ include file="/WEB-INF/jsp/templates/head.jsp" %>
<body>
<div class="container">
  <%@ include file="/WEB-INF/jsp/templates/messages.jsp" %>

  <form>
    <div class="row justify-content-center mb-4">
      <div class="col-xl-4 col-lg-6 col-12">
        <div class="text-center">
          <div class="input-group shadow-sm rounded-2">
            <input type="text" placeholder="<spring:message htmlEscape="true" code="product.search.placeholder"/>" name="search" class="form-control" aria-label="search" value="${param.search}">
            <button class="btn btn-primary button-color"><i class="fa fa-search"></i></button>
            <c:if test="${param.search != null || param.company_id != null || param.product_id != null || param.pool_status != null || param.request_status != null || param.order_by != null || param.desc != null}">
              <a href="${requestScope['javax.servlet.forward.request_uri']}" title="<spring:message htmlEscape="true" code="remove_filters"/>" class="btn btn-danger"><i class="fa fa-broom"></i></a>
            </c:if>
          </div>
        </div>
      </div>
    </div>

    <div class="row mt-4 justify-content-between">
      <div class="col-lg-3 pe-lg-5 pb-3">
        <div class="mb-3">
          <h5>
            <spring:message htmlEscape="true" code="total"/>: <span class="text-muted"><spring:message htmlEscape="true" code="request.total" arguments="${requests.list.size()}"/></span>
          </h5>
        </div>

        <div class="mb-3">
          <h5><spring:message htmlEscape="true" code="filters.company"/></h5>
          <div class="mt-2 input-group shadow-sm">
            <span class="input-group-text"><i class="fa fa-building"></i></span>
            <select name="company_id" class="form-control form-select" aria-label="company">
              <option value="" <c:if test="${param.company_id == null}">selected</c:if>>---------</option>
              <c:forEach items="${companies}" var="company">
                <option value="${company.id}" <c:if test="${param.company_id == company.id}">selected</c:if>>
                  <c:out value="${company.name}"/>
                </option>
              </c:forEach>
            </select>
          </div>
        </div>

        <div class="mb-3">
          <h5><spring:message htmlEscape="true" code="filters.product"/></h5>
          <div class="mt-2 input-group shadow-sm">
            <span class="input-group-text"><i class="fa fa-box"></i></span>
            <select name="product_id" class="form-control form-select" aria-label="product">
              <option value="" <c:if test="${param.product_id == null}">selected</c:if>>---------</option>
              <c:forEach items="${products}" var="product">
                <option value="${product.id}" <c:if test="${param.product_id == product.id}">selected</c:if>>
                  <c:out value="${product.name}"/>
                </option>
              </c:forEach>
            </select>
          </div>
        </div>

        <div class="mb-3">
          <h5><spring:message htmlEscape="true" code="pool_status"/></h5>
          <div class="mt-2 input-group shadow-sm">
            <span class="input-group-text"><i class="fa fa-chart-pie"></i></span>
            <select name="pool_status" class="form-control form-select" aria-label="pool_status">
              <option value="" <c:if test="${param.pool_status == ''}">selected</c:if>>---------</option>
              <option value="0" <c:if test="${param.pool_status == '0'}">selected</c:if>><spring:message htmlEscape="true" code="status.available"/></option>
              <option value="1" <c:if test="${param.pool_status == '1'}">selected</c:if>><spring:message htmlEscape="true" code="status.delivering"/></option>
              <option value="2" <c:if test="${param.pool_status == '2'}">selected</c:if>><spring:message htmlEscape="true" code="status.paused"/></option>
              <option value="3" <c:if test="${param.pool_status == '3'}">selected</c:if>><spring:message htmlEscape="true" code="status.cancelled"/></option>
              <option value="4" <c:if test="${param.pool_status == '4'}">selected</c:if>><spring:message htmlEscape="true" code="status.finished"/></option>
            </select>
          </div>
        </div>

        <div class="mb-3">
          <h5><spring:message htmlEscape="true" code="request_status"/></h5>
          <div class="mt-2 input-group shadow-sm">
            <span class="input-group-text"><i class="fa fa-chart-pie"></i></span>
            <select name="request_status" class="form-control form-select" aria-label="request_status">
              <option value="" <c:if test="${param.request_status == ''}">selected</c:if>>---------</option>
              <option value="0" <c:if test="${param.request_status == '0'}">selected</c:if>><spring:message htmlEscape="true" code="status.pending"/></option>
              <option value="1" <c:if test="${param.request_status == '1'}">selected</c:if>><spring:message htmlEscape="true" code="status.accepted"/></option>
              <option value="2" <c:if test="${param.request_status == '2'}">selected</c:if>><spring:message htmlEscape="true" code="status.rejected"/></option>
              <option value="3" <c:if test="${param.request_status == '3'}">selected</c:if>><spring:message htmlEscape="true" code="status.delivered"/></option>
            </select>
          </div>
        </div>
      </div>

      <div class="col-lg-9">
        <div class="d-flex justify-content-end mb-3">
          <div class="dropdown">
            <div class="filter-toggle rounded-pill py-1 px-3" data-bs-toggle="dropdown" aria-expanded="false">
              <i class="fa fa-filter me-2"></i><span class="fw-bold me-1"><spring:message htmlEscape="true" code="order_by"/>:</span>
              <c:if test="${param.order_by == 'r.total' && (param.desc == null || param.desc == false)}">
                <i class="fa fa-arrow-down-1-9 me-1"></i><spring:message htmlEscape="true" code="price"/> (<spring:message htmlEscape="true" code="asc"/>)
              </c:if>
              <c:if test="${param.order_by == 'r.total' && param.desc == true}">
                <i class="fa fa-arrow-down-9-1 me-1"></i><spring:message htmlEscape="true" code="price"/> (<spring:message htmlEscape="true" code="desc"/>)
              </c:if>
              <c:if test="${param.order_by == 'pool.status' && (param.desc == null || param.desc == false)}">
                <i class="fa fa-arrow-down-short-wide me-1"></i><spring:message htmlEscape="true" code="pool_status"/> (<spring:message htmlEscape="true" code="asc"/>)
              </c:if>
              <c:if test="${param.order_by == 'pool.status' && param.desc == true}">
                <i class="fa fa-arrow-down-wide-short me-1"></i><spring:message htmlEscape="true" code="pool_status"/> (<spring:message htmlEscape="true" code="desc"/>)
              </c:if>
              <c:if test="${(param.order_by == null || param.order_by == 'r.status') && (param.desc == null || param.desc == false)}">
                <i class="fa fa-arrow-down-short-wide me-1"></i><spring:message htmlEscape="true" code="request_status"/> (<spring:message htmlEscape="true" code="asc"/>)
              </c:if>
              <c:if test="${param.order_by == 'r.status' && param.desc == true}">
                <i class="fa fa-arrow-down-wide-short me-1"></i><spring:message htmlEscape="true" code="request_status"/> (<spring:message htmlEscape="true" code="desc"/>)
              </c:if>
            </div>
            <ul class="dropdown-menu dropdown-menu-end shadow">
              <li>
                <a class="dropdown-item <c:if test="${param.order_by == 'r.total' && (param.desc == null || param.desc == false)}">active</c:if>" href="<c:out value="${url_without_order_param}"/>order_by=r.total">
                  <i class="fa fa-arrow-down-1-9 me-2"></i><spring:message htmlEscape="true" code="price"/> (<spring:message htmlEscape="true" code="asc"/>)
                </a>
              </li>
              <li>
                <a class="dropdown-item <c:if test="${param.order_by == 'r.total' && param.desc == true}">active</c:if>" href="<c:out value="${url_without_order_param}"/>order_by=r.total&desc=true">
                  <i class="fa fa-arrow-down-9-1 me-2"></i><spring:message htmlEscape="true" code="price"/> (<spring:message htmlEscape="true" code="desc"/>)
                </a>
              </li>
              <li>
                <a class="dropdown-item <c:if test="${param.order_by == 'pool.status' && (param.desc == null || param.desc == false)}">active</c:if>" href="<c:out value="${url_without_order_param}"/>order_by=pool.status">
                  <i class="fa fa-arrow-down-short-wide me-2"></i><spring:message htmlEscape="true" code="pool_status"/> (<spring:message htmlEscape="true" code="asc"/>)
                </a>
              </li>
              <li>
                <a class="dropdown-item <c:if test="${param.order_by == 'pool.status' && param.desc == true}">active</c:if>" href="<c:out value="${url_without_order_param}"/>order_by=pool.status&desc=true">
                  <i class="fa fa-arrow-down-wide-short me-2"></i><spring:message htmlEscape="true" code="pool_status"/> (<spring:message htmlEscape="true" code="desc"/>)
                </a>
              </li>
              <li>
                <a class="dropdown-item <c:if test="${(param.order_by == null || param.order_by == 'r.status') && (param.desc == null || param.desc == false)}">active</c:if>" href="<c:out value="${url_without_order_param}"/>order_by=r.status">
                  <i class="fa fa-arrow-down-short-wide me-2"></i><spring:message htmlEscape="true" code="requests_made"/> (<spring:message htmlEscape="true" code="asc"/>)
                </a>
              </li>
              <li>
                <a class="dropdown-item <c:if test="${param.order_by == 'r.status' && param.desc == true}">active</c:if>" href="<c:out value="${url_without_order_param}"/>order_by=r.status&desc=true">
                  <i class="fa fa-arrow-down-wide-short me-2"></i><spring:message htmlEscape="true" code="requests_made"/> (<spring:message htmlEscape="true" code="desc"/>)
                </a>
              </li>
            </ul>
          </div>
        </div>

        <c:if test="${empty requests.list}">
          <div class="text-center">
            <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;" alt="Empty list">
            <c:if test="${param.search != null || param.company_id != null || param.product_id != null || param.pool_status != null || param.request_status != null}">
              <a href="${requestScope['javax.servlet.forward.request_uri']}" class="btn btn-danger shadow-sm">
                <i class="fa fa-broom me-2"></i><span><spring:message htmlEscape="true" code="remove_filters"/></span>
              </a>
            </c:if>
            <span class="aesthetic-text"><spring:message htmlEscape="true" code="empty_list"/></span>
          </div>
        </c:if>

        <c:if test="${not empty requests.list}">
          <div class="row">
            <c:set var="my_request" value="${0}"/>
            <c:forEach items="${requests.list}" var="request">
              <c:set value="${request.pool}" var="pool"/>
              <div class="col-md-6 mb-3">
                <%@ include file="/WEB-INF/jsp/templates/pool_card.jsp" %>
              </div>
            </c:forEach>
          </div>
        </c:if>

        <c:set var="paginator" value="${requests}" scope="request"/>
        <%@ include file="/WEB-INF/jsp/templates/page_navigator.jsp" %>
      </div>
    </div>
  </form>
</div>
</body>

<script>
    document.querySelectorAll('select').forEach(select => {
        select.addEventListener('change', function() {
            this.form.submit();
        });
    });
</script>
</html>