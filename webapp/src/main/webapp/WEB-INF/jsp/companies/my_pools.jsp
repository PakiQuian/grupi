<%@page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html>
<%@ include file="/templates/head.jsp" %>
<body>
<div class="container">
  <%@ include file="/templates/messages.jsp" %>

  <div class="card shadow mb-3">
    <div class="card-header">
      <div class="row d-flex justify-content-between">
        <div class="col-8">
          <h2><spring:message code="company_pools" arguments="${auth_user.company.name}"/></h2>
        </div>
        <div class="col-4 d-flex justify-content-end align-items-center">
          <a class="btn btn-primary button-color" href="${baseURL}pools/create?nexturl=my_pools"><i
            class="fa fa-circle-plus me-2"></i><spring:message code="pool.create"/></a>
        </div>
      </div>
    </div>

    <div class="row card-body">
      <div class="col-lg-12">
        <c:if test="${empty pools.list}">
          <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;"
               alt="Empty list">
        </c:if>
        <c:if test="${not empty pools.list}">

          <div class="accordion shadow rounded-2">
            <c:forEach items="${pools.list}" var="pool">
              <div class="accordion-item">
                <h2 class="accordion-header" id="panelsStayOpen-heading${pool.id}">
                  <button class="accordion-button collapsed p-2
                <c:if test="${pool.status == STATUS_WAITING}">status-waiting</c:if>
                <c:if test="${pool.status == STATUS_PAUSED}">status-paused</c:if>
                <c:if test="${pool.status == STATUS_DELIVERING}">status-delivering</c:if>
                <c:if test="${pool.status == STATUS_CANCELLED}">status-cancelled</c:if>
                <c:if test="${pool.status == STATUS_FINISHED}">status-finished</c:if>
                m-0" type="button" data-bs-toggle="collapse"
                          data-bs-target="#panelsStayOpen-collapse${pool.id}">
                    <i class="fa fa-boxes-stacked me-2"></i><spring:message code="pool_in_location"
                                                                            arguments="${pool.product.name}, ${pool.location.name}"/>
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
                            <img src="${baseURL}images/${pool.product.imageId}"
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
                            <td><c:out value="${pool.productsRequestedCount}"/></td>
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
                                <span class="text-success fw-bold" style="text-transform: uppercase"><spring:message code="status.finished"/></span>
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
                                <span class="text-secondary fw-bold" style="text-transform: uppercase"><spring:message code="status.waiting"/></span>
                              </td>
                            </tr>
                          </c:if>
                          </tbody>
                        </table>
                      </div>
                    </div>
                      <%--                    <div class="row d-flex justify-content-between align-items-center text-center">--%>
                      <%--                      <div class="col-2">--%>
                      <%--                        <a href="${baseURL}pools/${pool.id}?nexturl=my_pools"--%>
                      <%--                           class="btn btn-primary d-block mb-2 w-100 shadow">--%>
                      <%--                          <i class="fa fa-align-justify me-2"></i><spring:message code="details"/>--%>
                      <%--                        </a>--%>
                      <%--                        <c:if test="${pool.status == STATUS_WAITING || pool.status == STATUS_PAUSED}">--%>
                      <%--                        <a href="${baseURL}pools/${pool.id}/edit?nexturl=my_pools"--%>
                      <%--                           class="btn btn-primary button-color d-block mb-2 w-100 shadow"><i--%>
                      <%--                          class="fa fa-pencil me-2"></i><spring:message--%>
                      <%--                          code="edit"/>--%>
                      <%--                          </c:if>--%>
                      <%--                        </a>--%>
                      <%--                        <c:if test="${pool.status == STATUS_CANCELLED || pool.status == STATUS_FINISHED}">--%>
                      <%--                          <a href="${baseURL}pools/${pool.id}/copy"--%>
                      <%--                             class="btn btn-success d-block mb-2 w-100 shadow">--%>
                      <%--                            <i class="fa fa-arrows-rotate me-2"></i><spring:message code="restart_pool"/>--%>
                      <%--                          </a>--%>
                      <%--                        </c:if>--%>
                      <%--                      </div>--%>

                      <%--                      <div class="col-2">--%>
                      <%--                        <c:if test="${pool.status == STATUS_CANCELLED}">--%>
                      <%--                          <p class="text-danger fw-bold m-0" style="text-transform: uppercase"><spring:message--%>
                      <%--                            code="status.cancelled"/></p>--%>
                      <%--                        </c:if>--%>
                      <%--                        <c:if test="${pool.status == STATUS_FINISHED}">--%>
                      <%--                          <p class="text-success fw-bold m-0" style="text-transform: uppercase"><spring:message--%>
                      <%--                            code="status.finished"/></p>--%>
                      <%--                        </c:if>--%>
                      <%--                        <c:if test="${pool.status == STATUS_PAUSED}">--%>
                      <%--                          <p class="text-info fw-bold m-0" style="text-transform: uppercase"><spring:message--%>
                      <%--                            code="status.paused"/></p>--%>
                      <%--                        </c:if>--%>
                      <%--                        <c:if test="${pool.status == STATUS_WAITING}">--%>
                      <%--                          <p class="text-secondary fw-bold m-0" style="text-transform: uppercase"><spring:message--%>
                      <%--                            code="status.waiting"/></p>--%>
                      <%--                        </c:if>--%>
                      <%--                        <c:if test="${pool.status == STATUS_DELIVERING}">--%>
                      <%--                          <p class="text-warning fw-bold m-0" style="text-transform: uppercase"><spring:message--%>
                      <%--                            code="status.delivering"/></p>--%>
                      <%--                        </c:if>--%>
                      <%--                      </div>--%>

                      <%--                      <div class="col-2 text-center">--%>
                      <%--                        <spring:message code="pool_capacity" arguments="${pool.minQuantity}"/>--%>
                      <%--                      </div>--%>

                      <%--                      <div class="col-2 text-center">--%>
                      <%--                        <spring:message code="total_requests" arguments="${pool.productsRequestedCount}"/>--%>
                      <%--                      </div>--%>

                      <%--                      <div class="col-4 d-none d-md-block text-center">--%>
                      <%--                        <img src="${baseURL}images/${pool.product.imageId}" class="img-fluid rounded"--%>
                      <%--                             style="max-height: 100px; " alt="Product Image"/>--%>
                      <%--                      </div>--%>
                      <%--                    </div>--%>
                  </div>
                </div>
              </div>
            </c:forEach>
          </div>
        </c:if>
      </div>
    </div>
  </div>


  <c:set var="paginator" value="${pools}" scope="request"/>
  <%@ include file="/templates/page_navigator.jsp" %>
</div>
</body>
</html>
