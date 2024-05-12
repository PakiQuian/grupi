<%@page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<%@ include file="/templates/head.jsp" %>
<body>

<div class="container">
  <%@ include file="/templates/messages.jsp" %>

  <a href="<c:if test="${param.nexturl != null}">
                  ${baseURL}<c:out value="${param.nexturl}"/>
                </c:if>
                <c:if test="${param.nexturl == null}">
                  ${baseURL}products
                </c:if>" class="btn btn-link mb-1 text-decoration-none link-color fw-bold"><i
    class="fa fa-angle-left me-2"></i><spring:message
    code="back"/></a>

  <div class="mb-4">
    <div class="card shadow p-0">
      <div class="card-header"><i class="fa fa-circle-info me-2"></i><spring:message code="general_information"/></div>
      <div class="card-body">
        <div class="row">
          <div class="table-responsive col-md-8">
            <table class="table table-striped table-borderless mb-0">
              <tbody>
              <tr>
                <th scope="row"><spring:message code="company"/></th>
                <td>
                  <a href="${baseURL}companies/${pool.product.companyId}" class="text-decoration-none link-color">
                    <c:out value="${pool.product.company.name}"/>
                  </a>
                </td>
              </tr>
              <tr>
                <th scope="row"><spring:message code="product"/></th>
                <td>
                  <a href="${baseURL}products/${pool.productId}" class="text-decoration-none link-color">
                    <c:out value="${pool.product.name}"/>
                  </a>
                </td>
              </tr>
              <tr>
                <th scope="row"><spring:message code="category"/></th>
                <td>
                  <c:out value="${pool.product.category.name}"/>
                </td>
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
                <th scope="row"><spring:message code="pool.request_count"/></th>
                <td><c:out value="${pool.requestsCount}"/></td>
              </tr>
              <c:if test="${pool.canceled}">
                <tr>
                  <th scope="row"><spring:message code="status"/></th>
                  <td><spring:message code="status.cancelled"/></td>
                </tr>
              </c:if>
              <c:if test="${!pool.canceled}">
                <c:if test="${pool.finished}">
                  <tr>
                    <th scope="row"><spring:message code="status"/></th>
                    <td><spring:message code="status.finished"/></td>
                  </tr>
                </c:if>
                <c:if test="${!pool.finished}">
                  <c:if test="${pool.requestsCount < pool.minQuantity}">
                    <tr>
                      <th scope="row"><spring:message code="status"/></th>
                      <td><spring:message code="status.pending"/></td>
                    </tr>
                  </c:if>
                  <c:if test="${pool.requestsCount >= pool.minQuantity && not empty notDeliveredRequests}">
                    <tr>
                      <th scope="row"><spring:message code="status"/></th>
                      <td><spring:message code="status.delivering"/></td>
                    </tr>
                  </c:if>
                  <c:if test="${pool.requestsCount >= pool.minQuantity && empty notDeliveredRequests}">
                    <tr>
                      <th scope="row"><spring:message code="status"/></th>
                      <td><spring:message code="status.delivered"/></td>
                    </tr>
                  </c:if>
                </c:if>
              </c:if>
              </tbody>
            </table>
          </div>

          <div class="d-none d-md-flex align-items-center justify-content-center col-md-4">
            <c:if test="${pool.product.imageId != null}">
              <img src="${baseURL}images/${pool.product.imageId}" class="rounded"
                   style="height: 200px; object-fit: cover" alt="Company Image">
            </c:if>
            <c:if test="${pool.product.imageId == null}">
              <img src="${baseURL}media/business.svg" style="height: 200px; object-fit: cover" alt="Company Image">
            </c:if>
          </div>
        </div>
      </div>
    </div>
  </div>

  <!-- TODO: Botones para cancelar la pool o finalizar la pool cuando este todo entregado -->
  <!-- TODO: Boton para desentregar un request -->
  <c:if test="${auth_user.company != null && auth_user.companyId == pool.product.companyId}">
    <c:if test="${pool.requestsCount < pool.minQuantity}">
      <h1 class="mt-4 logo-color"><spring:message code="requests"/></h1>
      <hr>
      <div class="row mb-4">
        <c:set var="number" value="${0}"/>
        <c:forEach items="${notDeliveredRequests}" var="request">
          <c:set var="total" value="${pool.product.price * request.quantity}"/>
          <c:set var="number" value="${number + 1}"/>
          <div class="col-md-6">
            <div class="card shadow mb-4">
              <div class="card-header"><i class="fa fa-circle-info me-2"></i><spring:message code="request"/> <c:out
                value="${number}"/>
              </div>
              <div class="card-body">
                <div class="row mx-2">
                  <div class="row d-flex justify-content-between align-items-center">
                    <div class="col-6">
                      <div class="row">
                        <spring:message code="email"/>: <c:out value="${request.user.email}"/>
                      </div>
                      <div class="row">
                        <spring:message code="name"/>: <c:out
                        value="${request.user.firstName} ${request.user.lastName}"/>
                      </div>
                    </div>

                    <div class="col-3">
                      <div class="row">
                        <spring:message code="quantity"/>: <c:out value="${request.quantity}"/>
                      </div>
                      <div class="row">
                        <spring:message code="total"/>: $<c:out value="${total}"/>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </c:forEach>
      </div>
    </c:if>
    <c:if test="${pool.requestsCount >= pool.minQuantity}">
      <c:if test="${not empty notDeliveredRequests}">
        <h1 class="mt-4 logo-color"><spring:message code="to_deliver" arguments="${notDeliveredRequests.size()}"/></h1>
        <hr>
        <div class="row mb-4">
          <c:set var="number" value="${0}"/>
          <c:forEach items="${notDeliveredRequests}" var="request">
            <c:set var="total" value="${pool.product.price * request.quantity}"/>
            <c:set var="number" value="${number + 1}"/>
            <div class="col-md-6">
              <div class="card shadow mb-4">
                <div class="card-header"><i class="fa fa-circle-info me-2"></i><spring:message code="request"/> <c:out
                  value="${number}"/>
                </div>
                <div class="card-body">
                  <div class="row mx-2">
                    <div class="row d-flex justify-content-between align-items-center">
                      <div class="col-6">
                        <div class="row">
                          <spring:message code="email"/>: <c:out value="${request.user.email}"/>
                        </div>
                        <div class="row">
                          <spring:message code="name"/>: <c:out
                          value="${request.user.firstName} ${request.user.lastName}"/>
                        </div>
                      </div>

                      <div class="col-3">
                        <div class="row">
                          <spring:message code="quantity"/>: <c:out value="${request.quantity}"/>
                        </div>
                        <div class="row">
                          <spring:message code="total"/>: $<c:out value="${total}"/>
                        </div>
                      </div>

                      <div class="col-3 d-flex justify-content-end">
                        <form action="${baseURL}requests/${request.id}/toggle" method="post">
                          <button type="submit" class="btn btn-success"><i
                            class="fa fa-circle-check me-2"></i><spring:message code="deliver"/></button>
                        </form>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </c:forEach>
        </div>
      </c:if>

      <c:if test="${not empty notDeliveredRequests}">
      <h1 class="logo-color"><spring:message code="delivered" arguments="${deliveredRequests.size()}"/></h1>
      </c:if>
      <c:if test="${empty notDeliveredRequests}">
        <h1 class="logo-color"><spring:message code="everything_delivered" arguments="${deliveredRequests.size()}"/></h1>
      </c:if>
      <hr>
      <div class="row mb-4">
        <c:set var="number" value="${0}"/>
        <c:forEach items="${deliveredRequests}" var="request">
          <c:set var="total" value="${pool.product.price * request.quantity}"/>
          <c:set var="number" value="${number + 1}"/>
          <div class="col-6">
            <div class="card shadow mb-4">
              <div class="card-header"><i class="fa fa-circle-info me-2"></i><spring:message code="request"/> <c:out
                value="${number}"/>
              </div>
              <div class="card-body">
                <div class="row mx-2">
                  <div class="row d-flex justify-content-between align-items-center">
                    <div class="col-6">
                      <div class="row">
                        <spring:message code="email"/>: <c:out value="${request.user.email}"/>
                      </div>
                      <div class="row">
                        <spring:message code="name"/>: <c:out
                        value="${request.user.firstName} ${request.user.lastName}"/>
                      </div>
                    </div>

                    <div class="col-5">
                      <div class="row">
                        <spring:message code="quantity"/>: <c:out value="${request.quantity}"/>
                      </div>
                      <div class="row">
                        <spring:message code="total"/>: $<c:out value="${total}"/>
                      </div>
                    </div>

                    <div class="col-1 d-flex justify-content-end"><i class="fa fa-check text-success"></i></div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </c:forEach>
      </div>
    </c:if>
  </c:if>

  <c:if test="${auth_user.company == null || auth_user.companyId != pool.product.companyId}">
    <!-- TODO: Vista de consumidor-->
  </c:if>


</div>
</body>
</html>
