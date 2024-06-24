<%@page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html>
<c:set var="title" value="pools.list"/>
<%@ include file="/WEB-INF/jsp/templates/head.jsp" %>
<body>
<div class="container">
  <%@ include file="/WEB-INF/jsp/templates/messages.jsp" %>

  <form>
    <div class="row justify-content-center mb-4">
      <div class="col-xl-4 col-lg-6 col-12">
        <div class="text-center">
          <div class="input-group shadow-sm rounded-2">
            <input type="text" placeholder="<spring:message htmlEscape="true" code="product.search.placeholder"/>" name="search" class="form-control" aria-label="search" value="<c:out value="${param.search}"/>">
            <button class="btn btn-primary button-color"><i class="fa fa-search"></i></button>
            <c:if test="${param.search != null || param.company_id != null || param.price_min != null || param.price_max != null || param.location_id != null || param.category_id != null || param.order_by != null || param.desc != null}">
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
            <spring:message htmlEscape="true" code="total"/>: <span class="text-muted"><spring:message htmlEscape="true" code="pools.total" arguments="${pools.totalItems}"/></span>
          </h5>
        </div>

        <div class="mb-3">
          <h5><spring:message htmlEscape="true" code="filters.company"/></h5>
          <div class="mt-2 input-group shadow-sm">
            <span class="input-group-text"><i class="fa fa-building"></i></span>
            <select id="companySelect" name="company_id" class="form-control form-select" aria-label="company">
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
          <h5><spring:message htmlEscape="true" code="price"/></h5>
          <div class="row">
            <div class="col-6">
              <input type="number" placeholder="<spring:message htmlEscape="true" code="min"/>" name="price_min" class="form-control shadow-sm" id="price_min" value="${param.price_min}" aria-label="minimum_price" min="0" />
            </div>
            <div class="col-6">
              <input type="number" placeholder="<spring:message htmlEscape="true" code="max"/>" name="price_max" class="form-control shadow-sm" id="price_max" value="${param.price_max}" aria-label="maximum_price" min="0" />
            </div>
          </div>
        </div>

        <c:if test="${not empty locations}">
          <div class="mb-3">
            <h5><spring:message htmlEscape="true" code="filters.location"/></h5>
            <ul class="m-0 p-0">
              <c:forEach items="${locations}" var="location">
                <c:if test="${location.id != 1}">
                  <li style="list-style: none" class="mx-0 my-1">
                    <a href="<c:out value="${url_without_location_param}"/><c:if test="${param.location_id != location.id}">location_id=${location.id}</c:if>" class="text-decoration-none text-muted <c:if test="${param.location_id == location.id}">fw-bold</c:if>">
                      <c:if test="${param.location_id == location.id}"><i class="fa fa-angle-right me-2"></i></c:if><c:out value="${location.name}"/> (<c:out value="${location.poolsCount}"/>)
                    </a>
                  </li>
                </c:if>
              </c:forEach>
            </ul>
            <input type="hidden" value="${param.location_id}" name="location_id"/>
          </div>
        </c:if>

        <c:if test="${not empty categories}">
          <div class="mb-3">
            <h5><spring:message htmlEscape="true" code="filters.category"/></h5>
            <ul class="m-0 p-0">
              <c:forEach items="${categories}" var="category">
                <li style="list-style: none" class="mx-0 my-1">
                  <a href="<c:out value="${url_without_category_param}"/><c:if test="${param.category_id != category.id}">category_id=${category.id}</c:if>" class="text-decoration-none text-muted <c:if test="${param.category_id == category.id}">fw-bold</c:if>">
                    <c:if test="${param.category_id == category.id}"><i class="fa fa-angle-right me-2"></i></c:if><spring:message htmlEscape="true" code="category.${category.name}"/> (<c:out value="${category.poolsCount}"/>)
                  </a>
                </li>
              </c:forEach>
            </ul>
            <input type="hidden" value="${param.category_id}" name="category_id"/>
          </div>
        </c:if>
      </div>

      <div class="col-lg-9">
        <div class="d-flex justify-content-end mb-3">
          <div class="dropdown">
            <div class="filter-toggle rounded-pill py-1 px-3" data-bs-toggle="dropdown" aria-expanded="false">
              <i class="fa fa-filter me-2"></i><span class="fw-bold me-1"><spring:message htmlEscape="true" code="order_by"/>:</span>
              <c:if test="${param.order_by == 'product.name' && param.desc == false}">
                <i class="fa fa-arrow-down-a-z me-1"></i><spring:message htmlEscape="true" code="name"/> (<spring:message htmlEscape="true" code="asc"/>)
              </c:if>
              <c:if test="${param.order_by == 'product.name' && (param.desc == null || param.desc == true)}">
                <i class="fa fa-arrow-down-z-a me-1"></i><spring:message htmlEscape="true" code="name"/> (<spring:message htmlEscape="true" code="desc"/>)
              </c:if>
              <c:if test="${param.order_by == 'p.price' && param.desc == false}">
                <i class="fa fa-arrow-down-1-9 me-1"></i><spring:message htmlEscape="true" code="price"/> (<spring:message htmlEscape="true" code="asc"/>)
              </c:if>
              <c:if test="${param.order_by == 'p.price' && (param.desc == null || param.desc == true)}">
                <i class="fa fa-arrow-down-9-1 me-1"></i><spring:message htmlEscape="true" code="price"/> (<spring:message htmlEscape="true" code="desc"/>)
              </c:if>
              <c:if test="${param.order_by == 'product.rating' && param.desc == false}">
                <i class="fa fa-arrow-down-short-wide me-1"></i><spring:message htmlEscape="true" code="rating"/> (<spring:message htmlEscape="true" code="asc"/>)
              </c:if>
              <c:if test="${param.order_by == 'product.rating' && (param.desc == null || param.desc == true)}">
                <i class="fa fa-arrow-down-wide-short me-1"></i><spring:message htmlEscape="true" code="rating"/> (<spring:message htmlEscape="true" code="desc"/>)
              </c:if>
              <c:if test="${param.order_by == 'p.productsRequestedCount' && param.desc == false}">
                <i class="fa fa-arrow-down-short-wide me-1"></i><spring:message htmlEscape="true" code="requests_made"/> (<spring:message htmlEscape="true" code="asc"/>)
              </c:if>
              <c:if test="${(param.order_by == null || param.order_by == 'p.productsRequestedCount') && (param.desc == null || param.desc == true)}">
                <i class="fa fa-arrow-down-wide-short me-1"></i><spring:message htmlEscape="true" code="requests_made"/> (<spring:message htmlEscape="true" code="desc"/>)
              </c:if>
            </div>
            <ul class="dropdown-menu dropdown-menu-end shadow">
              <li>
                <a class="dropdown-item <c:if test="${param.order_by == 'product.name' && param.desc == false}">active</c:if>" href="<c:out value="${url_without_order_param}"/>order_by=product.name&desc=false">
                  <i class="fa fa-arrow-down-a-z me-2"></i><spring:message htmlEscape="true" code="name"/> (<spring:message htmlEscape="true" code="asc"/>)
                </a>
              </li>
              <li>
                <a class="dropdown-item <c:if test="${param.order_by == 'product.name' && (param.desc == null || param.desc == true)}">active</c:if>" href="<c:out value="${url_without_order_param}"/>order_by=product.name">
                  <i class="fa fa-arrow-down-z-a me-2"></i><spring:message htmlEscape="true" code="name"/> (<spring:message htmlEscape="true" code="desc"/>)
                </a>
              </li>
              <li>
                <a class="dropdown-item <c:if test="${param.order_by == 'p.price' && param.desc == false}">active</c:if>" href="<c:out value="${url_without_order_param}"/>order_by=p.price&desc=false">
                  <i class="fa fa-arrow-down-1-9 me-2"></i><spring:message htmlEscape="true" code="price"/> (<spring:message htmlEscape="true" code="asc"/>)
                </a>
              </li>
              <li>
                <a class="dropdown-item <c:if test="${param.order_by == 'p.price' && (param.desc == null || param.desc == true)}">active</c:if>" href="<c:out value="${url_without_order_param}"/>order_by=p.price">
                  <i class="fa fa-arrow-down-9-1 me-2"></i><spring:message htmlEscape="true" code="price"/> (<spring:message htmlEscape="true" code="desc"/>)
                </a>
              </li>
              <li>
                <a class="dropdown-item <c:if test="${param.order_by == 'product.rating' && param.desc == false}">active</c:if>" href="<c:out value="${url_without_order_param}"/>order_by=product.rating&desc=false">
                  <i class="fa fa-arrow-down-short-wide me-2"></i><spring:message htmlEscape="true" code="rating"/> (<spring:message htmlEscape="true" code="asc"/>)
                </a>
              </li>
              <li>
                <a class="dropdown-item <c:if test="${param.order_by == 'product.rating' && (param.desc == null || param.desc == true)}">active</c:if>" href="<c:out value="${url_without_order_param}"/>order_by=product.rating">
                  <i class="fa fa-arrow-down-wide-short me-2"></i><spring:message htmlEscape="true" code="rating"/> (<spring:message htmlEscape="true" code="desc"/>)
                </a>
              </li>
              <li>
                <a class="dropdown-item <c:if test="${param.order_by == 'p.productsRequestedCount' && param.desc == false}">active</c:if>" href="<c:out value="${url_without_order_param}"/>order_by=p.productsRequestedCount&desc=false">
                  <i class="fa fa-arrow-down-short-wide me-2"></i><spring:message htmlEscape="true" code="requests_made"/> (<spring:message htmlEscape="true" code="asc"/>)
                </a>
              </li>
              <li>
                <a class="dropdown-item <c:if test="${(param.order_by == null || param.order_by == 'p.productsRequestedCount') && (param.desc == null || param.desc == true)}">active</c:if>" href="<c:out value="${url_without_order_param}"/>order_by=p.productsRequestedCount">
                  <i class="fa fa-arrow-down-wide-short me-2"></i><spring:message htmlEscape="true" code="requests_made"/> (<spring:message htmlEscape="true" code="desc"/>)
                </a>
              </li>
            </ul>
          </div>
        </div>

        <c:if test="${empty pools.list}">
          <div class="text-center">
            <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;" alt="Empty list">
            <c:if test="${param.search != null || param.company_id != null || param.price_min != null || param.price_max != null || param.location_id != null || param.category_id != null}">
              <a href="${requestScope['javax.servlet.forward.request_uri']}" class="btn btn-danger">
                <i class="fa fa-broom me-2"></i><span><spring:message htmlEscape="true" code="remove_filters"/></span>
              </a>
            </c:if>
            <span class="aesthetic-text"><spring:message htmlEscape="true" code="empty_list"/></span>
          </div>
        </c:if>
        <c:if test="${not empty pools.list}">
          <div class="row">
            <c:forEach items="${pools.list}" var="pool">
              <div class="col-6 mb-3">
                <%@ include file="/WEB-INF/jsp/templates/pool_card.jsp" %>
              </div>
            </c:forEach>
          </div>
        </c:if>

        <c:set var="paginator" value="${pools}" scope="request"/>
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
