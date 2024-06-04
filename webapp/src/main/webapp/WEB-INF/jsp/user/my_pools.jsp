<%@page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html>
<%@ include file="/templates/head.jsp" %>
<body>
<div class="container">
  <%@ include file="/templates/messages.jsp" %>

  <!-- TODO: terminar esto -->
  <div class="row mb-4">
    <div class="col-3"></div>
    <div class="col-6">
      <div class="text-center">
        <div class="input-group shadow-sm rounded-2">
          <input type="text" placeholder="<spring:message code="product.search.placeholder"/>" name="search" class="form-control" aria-label="search" value="${param.search}">
          <c:if test="${param.search != null || param.company_id != null || param.price_min != null || param.price_max != null || param.location_id != null || param.category_id != null}">
            <a href="${requestScope['javax.servlet.forward.request_uri']}" class="btn btn-danger"><i class="fa fa-broom"></i></a>
          </c:if>
          <button class="btn btn-primary button-color"><i class="fa fa-search"></i></button>
        </div>
      </div>
    </div>
    <div class="col-3 text-center">
      <a class="btn btn-primary button-color shadow-sm" href="${baseURL}pools/create?nexturl=my_pools">
        <i class="fa fa-circle-plus me-2"></i><spring:message code="pool.create"/>
      </a>
    </div>
  </div>

  <div class="card shadow">
    <div class="card-body">
      <c:if test="${empty pools.list}">
        <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;"
             alt="Empty list">
      </c:if>
      <c:if test="${not empty pools.list}">
        <div class="accordion shadow-sm rounded-2">
          <c:forEach items="${pools.list}" var="pool">
            <div class="accordion-item">
              <h2 class="accordion-header" id="panelsStayOpen-heading${pool.id}">
                <button class="accordion-button collapsed p-2
                  <c:if test="${pool.status == STATUS_WAITING}">status-waiting</c:if>
                  <c:if test="${pool.status == STATUS_PAUSED}">status-paused</c:if>
                  <c:if test="${pool.status == STATUS_DELIVERING}">status-delivering</c:if>
                  <c:if test="${pool.status == STATUS_CANCELLED}">status-cancelled</c:if>
                  <c:if test="${pool.status == STATUS_FINISHED}">status-finished</c:if>
                  m-0 d-flex align-items-center w-100" type="button" data-bs-toggle="collapse" data-bs-target="#panelsStayOpen-collapse${pool.id}" aria-expanded="false" aria-controls="panelsStayOpen-collapse${pool.id}">
                  <span class="d-flex align-items-center col-4">
                    <i class="fa status-icon
                      <c:if test="${pool.status == STATUS_WAITING}">fa-hourglass-half</c:if>
                      <c:if test="${pool.status == STATUS_PAUSED}">fa-pause</c:if>
                      <c:if test="${pool.status == STATUS_DELIVERING}">fa-truck</c:if>
                      <c:if test="${pool.status == STATUS_CANCELLED}">fa-ban</c:if>
                      <c:if test="${pool.status == STATUS_FINISHED}">fa-flag-checkered</c:if>
                    "></i>
                    <span class="ms-2">
                      <spring:message code="pool_in_location" arguments="${pool.product.name}, ${pool.location.name}"/>
                    </span>
                  </span>
                  <span class="d-flex col-3">
                    <spring:message code="min_qty"/> <fmt:formatNumber value="${pool.minQuantity}"/>
                  </span>
                  <c:if test="${pool.status == STATUS_WAITING || pool.status == STATUS_PAUSED}">
                    <span class="d-flex col-2">
                      <span><spring:message code="requests_pending" arguments="${pool.pendingRequestsCount}"/></span>
                    </span>
                        <span class="d-flex col-2">
                      <span><spring:message code="requests_accepted" arguments="${pool.acceptedRequestsCount}"/></span>
                    </span>
                  </c:if>
                  <c:if test="${pool.status == STATUS_DELIVERING}">
                    <span class="d-flex col-2">
                      <span><spring:message code="requests_not_delivered" arguments="${pool.acceptedRequestsCount}"/></span>
                    </span>
                    <span class="d-flex col-2">
                      <span><spring:message code="requests_delivered" arguments="${pool.deliveredRequestsCount}"/></span>
                    </span>
                  </c:if>
                  <c:if test="${pool.status == STATUS_FINISHED}">
                      <%--                      TODO: arreglar esto--%>
                    <span class="d-flex col-2">
                    </span>
                    <span class="d-flex col-2">
                      <span><spring:message code="requests_delivered" arguments="${pool.deliveredRequestsCount}"/></span>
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
                          <a href="${baseURL}pools/${pool.id}?nexturl=my_pools"
                             class="btn btn-primary d-block mb-2 w-100 shadow">
                            <i class="fa fa-align-justify me-2"></i><spring:message
                            code="details"/>
                          </a>
                        </div>
                        <div class="col-6">
                          <c:if test="${pool.status == STATUS_WAITING || pool.status == STATUS_PAUSED}">
                          <a href="${baseURL}pools/${pool.id}/edit?nexturl=my_pools"
                             class="btn btn-primary button-color d-block mb-2 w-100 shadow"><i
                            class="fa fa-pencil me-2"></i><spring:message
                            code="edit"/>
                            </c:if>
                          </a>
                          <c:if test="${pool.status == STATUS_CANCELLED || pool.status == STATUS_FINISHED}">
                            <a href="${baseURL}pools/${pool.id}/copy"
                               class="btn btn-success d-block mb-2 w-100 shadow">
                              <i class="fa fa-arrows-rotate me-2"></i><spring:message code="restart_pool"/>
                            </a>
                          </c:if>
                        </div>
                      </div>
                      <div class="row d-flex justify-content-center align-items-center">
                        <div class="col d-none d-md-block text-center">
                          <img src="${baseURL}images/${pool.product.documentId}"
                               class="img-fluid rounded"
                               style="max-height: 120px;" alt="Product Image"/>
                        </div>
                      </div>
                    </div>
                    <div class="table-responsive col-md-8">
                      <table class="table table-sm table-striped table-borderless mb-0">
                        <tbody>
                        <tr>
                          <th scope="row"><spring:message code="product"/></th>
                          <td>
                            <a href="${baseURL}products/${pool.product.id}" class="text-decoration-none link-color">
                              <c:out value="${pool.product.name}"/>
                            </a>
                          </td>
                        </tr>
                        <tr>
                          <th scope="row"><spring:message code="category"/></th>
                          <td><spring:message code="category.${pool.product.category.name}"/></td>
                        </tr>
                        <tr>
                          <th scope="row"><spring:message code="location"/></th>
                          <td><c:out value="${pool.location.name}"/></td>
                        </tr>
                        <tr>
                          <th scope="row"><spring:message code="pool.minimun_quantity"/></th>
                          <td><c:out value="${pool.minQuantity}"/></td>
                        </tr>
                        <tr>
                          <th scope="row"><spring:message code="pool.products_requests_count"/></th>
                          <td><c:out value="${pool.acceptedOrDeliveredRequestsSum}"/></td>
                        </tr>
                        <c:if test="${pool.status == STATUS_CANCELLED}">
                          <tr>
                            <th scope="row"><spring:message code="status"/></th>
                            <td>
                              <span class="text-danger fw-bold" style="text-transform: uppercase"><spring:message code="status.cancelled"/></span>
                            </td>
                          </tr>
                        </c:if>
                        <c:if test="${pool.status == STATUS_DELIVERING}">
                          <tr>
                            <th scope="row"><spring:message code="status"/></th>
                            <td>
                              <span class="text-warning fw-bold" style="text-transform: uppercase"><spring:message code="status.delivering"/></span>
                            </td>
                          </tr>
                        </c:if>
                        <c:if test="${pool.status == STATUS_FINISHED}">
                          <tr>
                            <th scope="row"><spring:message code="status"/></th>
                            <td>
                              <span class="text-secondary fw-bold" style="text-transform: uppercase"><spring:message code="status.finished"/></span>
                            </td>
                          </tr>
                        </c:if>
                        <c:if test="${pool.status == STATUS_PAUSED}">
                          <tr>
                            <th scope="row"><spring:message code="status"/></th>
                            <td>
                              <span class="text-info fw-bold" style="text-transform: uppercase"><spring:message code="status.paused"/></span>
                            </td>
                          </tr>
                        </c:if>
                        <c:if test="${pool.status == STATUS_WAITING}">
                          <tr>
                            <th scope="row"><spring:message code="status"/></th>
                            <td>
                              <span class="text-success fw-bold" style="text-transform: uppercase"><spring:message code="status.waiting"/></span>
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
  <%@ include file="/templates/page_navigator.jsp" %>
</div>
</body>
</html>
