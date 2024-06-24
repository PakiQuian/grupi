<%@ page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html>
<c:set var="title" value="user.my_pools"/>
<%@ include file="/WEB-INF/jsp/templates/head.jsp" %>
<body>
<div class="container">
  <%@ include file="/WEB-INF/jsp/templates/messages.jsp" %>

  <form>
    <div class="row justify-content-between mb-4">
      <div class="col-3 d-flex justify-content-center">
        <div class="input-group shadow-sm">
          <span class="input-group-text"><i class="fa fa-chart-pie"></i></span>
          <select name="status" class="form-control form-select" aria-label="status">
            <option value="" <c:if test="${param.status == ''}">selected</c:if>><spring:message htmlEscape="true" code="all_status"/></option>
            <option value="0" <c:if test="${param.status == '0'}">selected</c:if>><spring:message htmlEscape="true" code="status.available"/></option>
            <option value="1" <c:if test="${param.status == '1'}">selected</c:if>><spring:message htmlEscape="true" code="status.delivering"/></option>
            <option value="2" <c:if test="${param.status == '2'}">selected</c:if>><spring:message htmlEscape="true" code="status.paused"/></option>
            <option value="3" <c:if test="${param.status == '3'}">selected</c:if>><spring:message htmlEscape="true" code="status.cancelled"/></option>
            <option value="4" <c:if test="${param.status == '4'}">selected</c:if>><spring:message htmlEscape="true" code="status.finished"/></option>
          </select>
        </div>
      </div>
      <script>
          document.querySelectorAll('select').forEach(select => {
              select.addEventListener('change', function() {
                  this.form.submit();
              });
          });
      </script>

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
      <div class="col-3 text-center" <c:if test="${empty current_user.company.cbu}">title="<spring:message htmlEscape="true" code="cbu_not_empty"/>"</c:if>>
        <a class="btn btn-primary button-color shadow-sm <c:if test="${empty current_user.company.cbu}">disabled</c:if>" href="${baseURL}pools/create">
          <i class="fa fa-circle-plus me-2"></i><spring:message htmlEscape="true" code="pool.create"/>
        </a>
      </div>
    </div>
  </form>

  <div class="d-flex justify-content-end mb-2">
    <div class="dropdown">
      <div class="filter-toggle rounded-pill py-1 px-3" data-bs-toggle="dropdown" aria-expanded="false">
        <i class="fa fa-filter me-2"></i><span class="fw-bold me-1"><spring:message htmlEscape="true" code="order_by"/>:</span>
        <c:if test="${param.order_by == 'product.name' && (param.desc == null || param.desc == false)}">
          <i class="fa fa-arrow-down-a-z me-1"></i><spring:message htmlEscape="true" code="name"/> (<spring:message htmlEscape="true" code="asc"/>)
        </c:if>
        <c:if test="${param.order_by == 'product.name' && param.desc == true}">
          <i class="fa fa-arrow-down-z-a me-1"></i><spring:message htmlEscape="true" code="name"/> (<spring:message htmlEscape="true" code="desc"/>)
        </c:if>
        <c:if test="${param.order_by == 'p.price' && (param.desc == null || param.desc == false)}">
          <i class="fa fa-arrow-down-1-9 me-1"></i><spring:message htmlEscape="true" code="price"/> (<spring:message htmlEscape="true" code="asc"/>)
        </c:if>
        <c:if test="${param.order_by == 'p.price' && param.desc == true}">
          <i class="fa fa-arrow-down-9-1 me-1"></i><spring:message htmlEscape="true" code="price"/> (<spring:message htmlEscape="true" code="desc"/>)
        </c:if>
        <c:if test="${param.order_by == 'product.rating' && (param.desc == null || param.desc == false)}">
          <i class="fa fa-arrow-down-short-wide me-1"></i><spring:message htmlEscape="true" code="rating"/> (<spring:message htmlEscape="true" code="asc"/>)
        </c:if>
        <c:if test="${param.order_by == 'product.rating' && param.desc == true}">
          <i class="fa fa-arrow-down-wide-short me-1"></i><spring:message htmlEscape="true" code="rating"/> (<spring:message htmlEscape="true" code="desc"/>)
        </c:if>
        <c:if test="${param.order_by == 'p.productsRequestedCount' && (param.desc == null || param.desc == false)}">
          <i class="fa fa-arrow-down-short-wide me-1"></i><spring:message htmlEscape="true" code="requests_made"/> (<spring:message htmlEscape="true" code="asc"/>)
        </c:if>
        <c:if test="${param.order_by == 'p.productsRequestedCount' && param.desc == true}">
          <i class="fa fa-arrow-down-wide-short me-1"></i><spring:message htmlEscape="true" code="requests_made"/> (<spring:message htmlEscape="true" code="desc"/>)
        </c:if>
        <c:if test="${(param.order_by == null || param.order_by == 'p.status') && (param.desc == null || param.desc == false)}">
          <i class="fa fa-arrow-down-short-wide me-1"></i><spring:message htmlEscape="true" code="status"/> (<spring:message htmlEscape="true" code="asc"/>)
        </c:if>
        <c:if test="${param.order_by == 'p.status' && param.desc == true}">
          <i class="fa fa-arrow-down-wide-short me-1"></i><spring:message htmlEscape="true" code="status"/> (<spring:message htmlEscape="true" code="desc"/>)
        </c:if>
      </div>
      <ul class="dropdown-menu dropdown-menu-end shadow">
        <li>
          <a class="dropdown-item <c:if test="${param.order_by == 'product.name' && (param.desc == null || param.desc == false)}">active</c:if>" href="<c:out value="${url_without_order_param}"/>order_by=product.name">
            <i class="fa fa-arrow-down-a-z me-2"></i><spring:message htmlEscape="true" code="name"/> (<spring:message htmlEscape="true" code="asc"/>)
          </a>
        </li>
        <li>
          <a class="dropdown-item <c:if test="${param.order_by == 'product.name' && param.desc == true}">active</c:if>" href="<c:out value="${url_without_order_param}"/>order_by=product.name&desc=true">
            <i class="fa fa-arrow-down-z-a me-2"></i><spring:message htmlEscape="true" code="name"/> (<spring:message htmlEscape="true" code="desc"/>)
          </a>
        </li>
        <li>
          <a class="dropdown-item <c:if test="${param.order_by == 'p.price' && (param.desc == null || param.desc == false)}">active</c:if>" href="<c:out value="${url_without_order_param}"/>order_by=p.price">
            <i class="fa fa-arrow-down-1-9 me-2"></i><spring:message htmlEscape="true" code="price"/> (<spring:message htmlEscape="true" code="asc"/>)
          </a>
        </li>
        <li>
          <a class="dropdown-item <c:if test="${param.order_by == 'p.price' && param.desc == true}">active</c:if>" href="<c:out value="${url_without_order_param}"/>order_by=p.price&desc=true">
            <i class="fa fa-arrow-down-9-1 me-2"></i><spring:message htmlEscape="true" code="price"/> (<spring:message htmlEscape="true" code="desc"/>)
          </a>
        </li>
        <li>
          <a class="dropdown-item <c:if test="${param.order_by == 'product.rating' && (param.desc == null || param.desc == false)}">active</c:if>" href="<c:out value="${url_without_order_param}"/>order_by=product.rating">
            <i class="fa fa-arrow-down-short-wide me-2"></i><spring:message htmlEscape="true" code="rating"/> (<spring:message htmlEscape="true" code="asc"/>)
          </a>
        </li>
        <li>
          <a class="dropdown-item <c:if test="${param.order_by == 'product.rating' && param.desc == true}">active</c:if>" href="<c:out value="${url_without_order_param}"/>order_by=product.rating&desc=true">
            <i class="fa fa-arrow-down-wide-short me-2"></i><spring:message htmlEscape="true" code="rating"/> (<spring:message htmlEscape="true" code="desc"/>)
          </a>
        </li>
        <li>
          <a class="dropdown-item <c:if test="${param.order_by == 'p.productsRequestedCount' && (param.desc == null || param.desc == false)}">active</c:if>" href="<c:out value="${url_without_order_param}"/>order_by=p.productsRequestedCount">
            <i class="fa fa-arrow-down-short-wide me-2"></i><spring:message htmlEscape="true" code="requests_made"/> (<spring:message htmlEscape="true" code="asc"/>)
          </a>
        </li>
        <li>
          <a class="dropdown-item <c:if test="${param.order_by == 'p.productsRequestedCount' && param.desc == true}">active</c:if>" href="<c:out value="${url_without_order_param}"/>order_by=p.productsRequestedCount&desc=true">
            <i class="fa fa-arrow-down-wide-short me-2"></i><spring:message htmlEscape="true" code="requests_made"/> (<spring:message htmlEscape="true" code="desc"/>)
          </a>
        </li>
        <li>
          <a class="dropdown-item <c:if test="${(param.order_by == null || param.order_by == 'p.status') && (param.desc == null || param.desc == false)}">active</c:if>" href="<c:out value="${url_without_order_param}"/>order_by=p.status">
            <i class="fa fa-arrow-down-short-wide me-2"></i><spring:message htmlEscape="true" code="status"/> (<spring:message htmlEscape="true" code="asc"/>)
          </a>
        </li>
        <li>
          <a class="dropdown-item <c:if test="${param.order_by == 'p.status' && param.desc == true}">active</c:if>" href="<c:out value="${url_without_order_param}"/>order_by=p.status&desc=true">
            <i class="fa fa-arrow-down-wide-short me-2"></i><spring:message htmlEscape="true" code="status"/> (<spring:message htmlEscape="true" code="desc"/>)
          </a>
        </li>
      </ul>
    </div>
  </div>

  <div class="card shadow">
    <div class="card-body">
      <c:if test="${empty pools.list}">
        <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;" alt="Empty list">
      </c:if>
      <c:if test="${not empty pools.list}">
        <div class="accordion shadow-sm rounded-2">
          <c:forEach items="${pools.list}" var="pool">
            <div class="accordion-item">
              <h2 class="accordion-header" id="panelsStayOpen-heading${pool.id}">
                <button class="accordion-button collapsed p-2
                  <c:if test="${pool.status == pool_status[0]}">status-available</c:if>
                  <c:if test="${pool.status == pool_status[2]}">status-paused</c:if>
                  <c:if test="${pool.status == pool_status[1]}">status-delivering</c:if>
                  <c:if test="${pool.status == pool_status[3]}">status-cancelled</c:if>
                  <c:if test="${pool.status == pool_status[4]}">status-finished</c:if>
                  m-0 d-flex align-items-center w-100" type="button" data-bs-toggle="collapse" data-bs-target="#panelsStayOpen-collapse${pool.id}" aria-expanded="false" aria-controls="panelsStayOpen-collapse${pool.id}">
                  <span class="d-flex align-items-center col-3">
                    <i class="fa status-icon
                      <c:if test="${pool.status == pool_status[0]}">fa-hourglass-half</c:if>
                      <c:if test="${pool.status == pool_status[2]}">fa-pause</c:if>
                      <c:if test="${pool.status == pool_status[1]}">fa-truck</c:if>
                      <c:if test="${pool.status == pool_status[3]}">fa-ban</c:if>
                      <c:if test="${pool.status == pool_status[4]}">fa-flag-checkered</c:if>
                    "></i>
                    <span class="ms-2 text-truncate" title="<spring:message htmlEscape="true" code="pool_in_location" arguments="${pool.product.name}^${pool.location.name}" argumentSeparator="^" htmlEscape="true"/>">
                      <spring:message htmlEscape="true" code="pool_in_location" arguments="${pool.product.name}^${pool.location.name}" argumentSeparator="^" />
                    </span>
                  </span>
                  <span class="d-flex col-3 ms-4">
                    <spring:message htmlEscape="true" code="min_qty"/> <fmt:formatNumber value="${pool.minQuantity}"/>
                  </span>
                  <c:if test="${pool.status == pool_status[0] || pool.status == pool_status[2]}">
                    <span class="d-flex col-2">
                      <span><spring:message htmlEscape="true" code="requests_pending" arguments="${pool.pendingRequestsCount},${pool.pendingRequestsSum}"/></span>
                    </span>
                        <span class="d-flex col-2">
                      <span><spring:message htmlEscape="true" code="requests_accepted" arguments="${pool.acceptedRequestsCount},${pool.acceptedRequestsSum}"/></span>
                    </span>
                  </c:if>
                  <c:if test="${pool.status == pool_status[1]}">
                    <span class="d-flex col-2">
                      <span><spring:message htmlEscape="true" code="requests_not_delivered" arguments="${pool.acceptedRequestsCount},${pool.acceptedRequestsSum}"/></span>
                    </span>
                    <span class="d-flex col-2">
                      <span><spring:message htmlEscape="true" code="requests_delivered" arguments="${pool.deliveredRequestsCount},${pool.deliveredRequestsSum}"/></span>
                    </span>
                  </c:if>
                  <c:if test="${pool.status == pool_status[4]}">
                    <span class="d-flex col-2">
                    </span>
                    <span class="d-flex col-2">
                      <span><spring:message htmlEscape="true" code="requests_delivered" arguments="${pool.deliveredRequestsCount},${pool.deliveredRequestsSum}"/></span>
                    </span>
                  </c:if>
                </button>
              </h2>
              <div id="panelsStayOpen-collapse${pool.id}" class="accordion-collapse collapse">
                <div class="accordion-body">
                  <div class="row">
                    <div class="col-md-4">
                      <div class="row mb-2">
                        <div class="col-6">
                          <a href="${baseURL}pools/${pool.id}" class="btn btn-primary d-block mb-2 w-100 shadow">
                            <i class="fa fa-align-justify me-2"></i><spring:message htmlEscape="true" code="details"/>
                          </a>
                        </div>
                        <div class="col-6">
                          <c:if test="${pool.status == pool_status[0] || pool.status == pool_status[2]}">
                            <a href="${baseURL}pools/${pool.id}/edit?nexturl=my_pools" class="btn btn-primary button-color d-block mb-2 w-100 shadow">
                              <i class="fa fa-pencil me-2"></i><spring:message htmlEscape="true" code="edit"/>
                            </a>
                          </c:if>
                          <c:if test="${pool.status == pool_status[3] || pool.status == pool_status[4]}">
                            <a href="${baseURL}pools/${pool.id}/copy"
                               class="btn btn-success d-block mb-2 w-100 shadow">
                              <i class="fa fa-arrows-rotate me-2"></i><spring:message htmlEscape="true" code="restart_pool"/>
                            </a>
                          </c:if>
                        </div>
                      </div>
                      <div class="row d-flex justify-content-center align-items-center">
                        <div class="col d-none d-md-block text-center">
                          <img src="${baseURL}images/${pool.product.documentId}" class="img-fluid rounded" style="max-height: 120px;" alt="Product Image"/>
                        </div>
                      </div>
                    </div>
                    <div class="table-responsive col-md-8">
                      <table class="table table-sm table-striped table-borderless mb-0">
                        <tbody>
                        <tr>
                          <th scope="row" style="width: 35%"><spring:message htmlEscape="true" code="product"/></th>
                          <td>
                            <a href="${baseURL}products/${pool.product.id}" class="text-decoration-none link-color">
                              <c:out value="${pool.product.name}"/>
                            </a>
                          </td>
                        </tr>
                        <tr>
                          <th scope="row"><spring:message htmlEscape="true" code="category"/></th>
                          <td><spring:message htmlEscape="true" code="category.${pool.product.category.name}"/></td>
                        </tr>
                        <tr>
                          <th scope="row"><spring:message htmlEscape="true" code="location"/></th>
                          <td><c:out value="${pool.location.name}"/></td>
                        </tr>
                        <tr>
                          <th scope="row"><spring:message htmlEscape="true" code="pool.down_payment"/></th>
                          <c:if test="${pool.downPayment == 0}">
                            <td><spring:message htmlEscape="true" code="no_down_payment_needed"/></td>
                          </c:if>
                          <c:if test="${pool.downPayment != 0}">
                            <td><c:out value="${pool.downPayment}"/>%</td>
                          </c:if>
                        </tr>
                        <tr>
                          <th scope="row"><spring:message htmlEscape="true" code="pool.minimun_quantity"/></th>
                          <td><c:out value="${pool.minQuantity}"/></td>
                        </tr>
                        <c:if test="${pool.status == pool_status[3]}">
                          <tr>
                            <th scope="row"><spring:message htmlEscape="true" code="status"/></th>
                            <td>
                              <span class="text-danger fw-bold" style="text-transform: uppercase"><spring:message htmlEscape="true" code="status.cancelled"/></span>
                            </td>
                          </tr>
                        </c:if>
                        <c:if test="${pool.status == pool_status[1]}">
                          <tr>
                            <th scope="row"><spring:message htmlEscape="true" code="status"/></th>
                            <td>
                              <span class="text-warning fw-bold" style="text-transform: uppercase"><spring:message htmlEscape="true" code="status.delivering"/></span>
                            </td>
                          </tr>
                        </c:if>
                        <c:if test="${pool.status == pool_status[4]}">
                          <tr>
                            <th scope="row"><spring:message htmlEscape="true" code="status"/></th>
                            <td>
                              <span class="text-secondary fw-bold" style="text-transform: uppercase"><spring:message htmlEscape="true" code="status.finished"/></span>
                            </td>
                          </tr>
                        </c:if>
                        <c:if test="${pool.status == pool_status[2]}">
                          <tr>
                            <th scope="row"><spring:message htmlEscape="true" code="status"/></th>
                            <td>
                              <span class="text-info fw-bold" style="text-transform: uppercase"><spring:message htmlEscape="true" code="status.paused"/></span>
                            </td>
                          </tr>
                        </c:if>
                        <c:if test="${pool.status == pool_status[0]}">
                          <tr>
                            <th scope="row"><spring:message htmlEscape="true" code="status"/></th>
                            <td>
                              <span class="text-success fw-bold" style="text-transform: uppercase"><spring:message htmlEscape="true" code="status.available"/></span>
                            </td>
                          </tr>
                        </c:if>
                        </tbody>
                      </table>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </c:forEach>
        </div>
      </c:if>
    </div>
  </div>

  <c:set var="paginator" value="${pools}" scope="request"/>
  <%@ include file="/WEB-INF/jsp/templates/page_navigator.jsp" %>
</div>
</body>
</html>
