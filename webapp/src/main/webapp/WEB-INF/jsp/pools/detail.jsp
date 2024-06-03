<%@page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html>
<%@ include file="/templates/head.jsp" %>
<body>

<div class="container">
  <%@ include file="/templates/messages.jsp" %>

  <c:if test="${auth_user == null || auth_user.company == null || auth_user.company.id != pool.product.company.id}">
    <div class="modal modal-lg fade" id="request-interaction" tabindex="-1" aria-hidden="true">
      <div class="modal-dialog">
        <div class="modal-content">
          <div class="modal-header">
            <c:if test="${request != null}">
              <h1 class="modal-title fs-5"><spring:message code="edit_your_request"/></h1>
            </c:if>
            <c:if test="${request == null}">
              <h1 class="modal-title fs-5"><spring:message code="make_your_request"/></h1>
            </c:if>
            <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
          </div>

          <form:form modelAttribute="request_form" action="${baseURL}pools/${pool.id}/requests/create" method="post">
            <div class="modal-body">
              <div class="table-responsive">
                <table class="table table-striped table-borderless">
                  <tr>
                    <th scope="row"><spring:message code="pool.minimun_quantity"/></th>
                    <td><c:out value="${pool.minQuantity}"/></td>
                  </tr>
                  <tr>
                    <th scope="row"><spring:message code="pool.products_requests_count"/></th>
                    <td><c:out value="${pool.productsRequestedCount}"/></td>
                  </tr>
                  <tr>
                    <th scope="row"><spring:message code="available_items"/></th>
                    <td><c:out value="${pool.minQuantity - pool.productsRequestedCount}"/></td>
                  </tr>
                  <c:if test="${request != null}">
                    <tr>
                      <th scope="row"><spring:message code="your_request"/></th>
                      <td><c:out value="${request.quantity}"/></td>
                    </tr>
                  </c:if>
                  <tr>
                    <th scope="row"><spring:message code="price_per_item"/></th>
                    <td><fmt:formatNumber value="${pool.product.price}" type="currency"/></td>
                  </tr>
                </table>
              </div>

              <fieldset>
                <div class="my-3">
                  <form:label path="quantity" cssClass="form-label"><spring:message code="quantity"/></form:label>
                  <div class="input-group">
                    <span class="input-group-text"><i class="fa fa-layer-group"></i></span>
                    <c:if test="${request != null}">
                      <form:input path="quantity" min="1"
                                  max="${pool.minQuantity - pool.productsRequestedCount + request.quantity}"
                                  type="number" cssClass="form-control" value="${request.quantity}"
                                  required="required"/>
                      <span class="input-group-text">
                        <spring:message code="total"/>: <span id="total"><fmt:formatNumber
                        value="${request.quantity * pool.product.price}" type="currency"/></span>
                      </span>
                    </c:if>
                    <c:if test="${request == null}">
                      <form:input path="quantity" min="1" max="${pool.minQuantity - pool.productsRequestedCount}"
                                  type="number" cssClass="form-control" required="required"/>
                      <span class="input-group-text"><spring:message code="total"/>: $<span id="total">0</span></span>
                    </c:if>
                  </div>
                  <form:errors path="quantity" cssClass="text-danger" element="p"/>
                </div>

                <form:input type="hidden" path="nextURL" value="pools/${pool.id}"/>
              </fieldset>
            </div>
            <div class="modal-footer">
              <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">
                <i class="fa fa-close me-2"></i><spring:message code="close"/>
              </button>
              <button class="btn btn-success">
                <c:if test="${request != null}">
                  <i class="fa fa-save me-2"></i><spring:message code="save"/>
                </c:if>
                <c:if test="${request == null}">
                  <i class="fa fa-right-to-bracket me-2"></i><spring:message code="send"/>
                </c:if>
              </button>
            </div>
          </form:form>
        </div>
      </div>
    </div>

    <script>
        const quantityInput = document.querySelector('input[name="quantity"]');
        const total = document.querySelector('#total');

        quantityInput.addEventListener('input', () => {
            const quantity = quantityInput.value;
            if (quantity === '') {
                total.textContent = '0';
                return;
            }
            const price = ${pool.product.price};
            total.textContent = `\${(quantity * price).toLocaleString()}`;
        });
    </script>

    <c:if test="${error}">
      <script>
          $(window).on('load', () => {
              $('#request-interaction').modal('show');
          })
      </script>
    </c:if>
  </c:if>

  <c:if test="${request != null}">
    <div class="modal fade" id="request-deletion" tabindex="-1" aria-hidden="true">
      <div class="modal-dialog">
        <div class="modal-content">
          <div class="modal-header">
            <h1 class="modal-title fs-5"><spring:message code="delete_request"/></h1>
            <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
          </div>
          <form action="${baseURL}requests/${request.id}/delete" method="post">
            <div class="modal-body">
              <div class="alert alert-warning">
                <i class="fa fa-exclamation-triangle me-2"></i><spring:message code="delete_request_confirmation"/>
                <input type="hidden" name="nexturl" value="pools/${pool.id}"/>
              </div>
            </div>
            <div class="modal-footer">
              <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">
                <i class="fa fa-close me-2"></i><spring:message code="cancel"/>
              </button>
              <button class="btn btn-danger">
                <i class="fa fa-trash me-2"></i><spring:message code="delete"/>
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </c:if>
  <!-- MODAL: Cancel Pool -->
  <c:if
    test="${auth_user != null && auth_user.company != null && auth_user.company.id == pool.product.company.id && (pool.status == STATUS_WAITING || pool.status == STATUS_PAUSED)}">
    <div class="modal fade" id="pool_deletion" tabindex="-1" aria-hidden="true">
      <div class="modal-dialog">
        <div class="modal-content">
          <div class="modal-header">
            <h1 class="modal-title fs-5"><spring:message code="delete_pool"/></h1>
            <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
          </div>
          <form action="${baseURL}pools/${pool.id}/cancel" method="post">
            <div class="modal-body">
              <div class="alert alert-warning">
                <i class="fa fa-exclamation-triangle me-2"></i><spring:message code="delete_pool_confirmation"/>
                <input type="hidden" name="nexturl" value="pools/${pool.id}"/>
              </div>
            </div>
            <div class="modal-footer">
              <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">
                <i class="fa fa-close me-2"></i><spring:message code="back"/>
              </button>
              <button class="btn btn-danger">
                <i class="fa fa-trash me-2"></i><spring:message code="cancel"/>
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </c:if>

  <%--  BUTTONS--%>

  <c:if test="${auth_user != null && auth_user.company != null && auth_user.company.id == pool.product.company.id}">
    <div class="row justify-content-evenly mb-3">
      <c:if test="${pool.status == STATUS_WAITING || pool.status == STATUS_PAUSED}">
        <c:if test="${pool.status == STATUS_WAITING}">
          <div class="col">
            <form action="${baseURL}pools/${pool.id}/pause" method="post">
              <div class="d-grid">
                <button type="submit" class="btn btn-info shadow">
                  <i class="fa fa-pause me-2"></i><spring:message code="pause"/>
                </button>
              </div>
            </form>
          </div>
        </c:if>
        <c:if test="${pool.status == STATUS_PAUSED}">
          <div class="col">
            <form action="${baseURL}pools/${pool.id}/await" method="post">
              <div class="d-grid">
                <button type="submit" class="btn btn-info shadow">
                  <i class="fa fa-play me-2"></i><spring:message code="resume"/>
                </button>
              </div>
            </form>
          </div>
        </c:if>
        <c:if test="${pool.acceptedRequestsCount >= pool.minQuantity}">
          <div class="col">
            <form action="${baseURL}pools/${pool.id}/deliver" method="post">
              <div class="d-grid">
                <button type="submit" class="btn btn-warning shadow">
                  <i class="fa fa-truck me-2"></i><spring:message code="start_delivery"/>
                </button>
              </div>
            </form>
          </div>
        </c:if>
        <div class="col">
          <div class="d-grid">
            <button type="button" class="btn btn-danger shadow" data-bs-toggle="modal" data-bs-target="#pool_deletion">
              <i class="fa fa-trash me-2"></i><spring:message code="cancel"/>
            </button>
          </div>
        </div>
      </c:if>
      <c:if test="${pool.status == STATUS_DELIVERING && pool.acceptedRequestsCount == 0}">
        <div class="col">
          <form action="${baseURL}pools/${pool.id}/finish" method="post">
            <div class="d-grid">
              <button type="submit" class="btn btn-primary button-color shadow">
                <i class="fa fa-flag-checkered me-2"></i><spring:message code="pool.finish"/>
              </button>
            </div>
          </form>
        </div>
      </c:if>
    </div>
  </c:if>

  <%--  CARD  --%>

  <div class="row d-flex justify-content-evenly my-4">
    <div class="col-7">
      <div class="card shadow">
        <div class="card-body">
          <div class="row">
            <h2 class="card-title">
              <a href="${baseURL}products/${pool.product.id}" class="text-decoration-none link-color">
                <i class="fa fa-box me-2"></i><c:out value="${pool.product.name}"/>
              </a>
            </h2>
            <h3><fmt:formatNumber value="${pool.product.price}" type="currency"/></h3>
            <span class="mt-1"><spring:message code="category"/>: <a
              href="${baseURL}pools?category_id=${pool.product.category.id}"
              class="link-color text-decoration-none"><c:out
              value="${pool.product.category.name}"/></a></span>
            <span class="mt-1"><spring:message code="location"/>: <a
              href="${baseURL}pools?location_id=${pool.location.id}"
              class="link-color text-decoration-none"><c:out
              value="${pool.location.name}"/></a></span>
            <span class="mt-1"><spring:message code="created_at"/>: <c:out
              value="${pool.createdAt.toLocaleString()}"/></span>
            <span class="mt-3"><c:out value="${pool.product.description}"/></span>
          </div>
        </div>
        <ul class="list-group list-group-flush">
          <li class="list-group-item">
            <a href="${baseURL}companies/${pool.product.company.id}" class="text-decoration-none link-color">
              <i class="fa fa-building me-2"></i><c:out value="${pool.product.company.name}"/>
            </a>
          </li>
        </ul>

        <c:set var="pendingPercentage" scope="session" value="${pool.pendingRequestsSum * 100 / pool.minQuantity}"/>
        <c:set var="acceptedPercentage" scope="session"
               value="${(pool.acceptedRequestsSum + pool.deliveredRequestsSum) * 100 / pool.minQuantity}"/>
        <div class="mt-4 mb-2 mx-2">
          <div class="progress">
            <div class="progress-bar
                  <c:if test="${pendingPercentage < 15}">bg-danger</c:if>
                  <c:if test="${pendingPercentage >= 15 && pendingPercentage < 50}">bg-warning</c:if>
                  <c:if test="${pendingPercentage >= 50}">bg-success</c:if>" role="progressbar"
                 style="width: ${pendingPercentage}%;">
            </div>
            <div class="progress-bar bg-violet" style="width: ${acceptedPercentage}%;"></div>
          </div>
          <p class="text-center text-muted mb-0" title="Pending products/Accepted products/Minimum products"><c:out
            value="${pool.pendingRequestsSum}"/>/<c:out
            value="${pool.acceptedRequestsSum + pool.deliveredRequestsSum}"/>/<c:out value="${pool.minQuantity}"/></p>
        </div>

        <c:if test="${auth_user == null}">
          <div class="d-grid p-2">
            <a href="${baseURL}login" class="btn btn-primary button-color">
              <i class="fa fa-right-to-bracket me-2"></i><spring:message code="make_your_request"/>
            </a>
          </div>
        </c:if>
        <c:if
          test="${auth_user != null && auth_user.company == null && (pool.status == STATUS_WAITING || pool.status == STATUS_PAUSED) }">
          <div class="d-grid p-2">
            <c:if test="${request != null && request.status == REQUEST_STATUS_PENDING}">
              <button type="button" class="btn btn-primary button-color" data-bs-toggle="modal"
                      data-bs-target="#request-interaction">
                <i class="fa fa-edit me-2"></i><spring:message code="edit_your_request"/>
              </button>
            </c:if>
            <c:if
              test="${request != null && (request.status == REQUEST_STATUS_PENDING || request.status == REQUEST_STATUS_ACCEPTED) }">
              <button type="button" class="btn btn-danger mt-2" data-bs-toggle="modal"
                      data-bs-target="#request-deletion">
                <i class="fa fa-trash me-2"></i><spring:message code="delete_request"/>
              </button>
            </c:if>
            <c:if test="${request == null}">
              <button type="button" class="btn btn-primary button-color" data-bs-toggle="modal"
                      data-bs-target="#request-interaction">
                <i class="fa fa-right-to-bracket me-2"></i><spring:message code="make_your_request"/>
              </button>
            </c:if>
          </div>
        </c:if>
      </div>
    </div>
    <div class="col-5 text-center">
      <div class="card shadow">
        <figure class="m-0">
          <c:if test="${pool.product.imageId != null}">
            <img src="${baseURL}images/${pool.product.imageId}" class="rounded-0 card-img-bottom rounded-top"
                 style="height: 400px; object-fit: cover;" alt="Company Image">
          </c:if>
          <c:if test="${pool.product.imageId == null}">
            <img src="${baseURL}media/business.svg" class="card-img-bottom"
                 style="height: 400px; object-fit: cover;" alt="Company Image">
          </c:if>
          <figcaption style="text-transform: uppercase" class="fw-bold rounded-bottom py-3
                  <c:if test="${pool.status == STATUS_WAITING}">status-waiting</c:if>
                  <c:if test="${pool.status == STATUS_PAUSED}">status-paused</c:if>
                  <c:if test="${pool.status == STATUS_DELIVERING}">status-delivering</c:if>
                  <c:if test="${pool.status == STATUS_CANCELLED}">status-cancelled</c:if>
                  <c:if test="${pool.status == STATUS_FINISHED}">status-finished</c:if>">
            <c:if test="${pool.status == STATUS_CANCELLED}">
              <spring:message code="status.cancelled"/>
            </c:if>
            <c:if test="${pool.status == STATUS_DELIVERING}">
              <spring:message code="status.delivering"/>
            </c:if>
            <c:if test="${pool.status == STATUS_FINISHED}">
              <spring:message code="status.finished"/>
            </c:if>
            <c:if test="${pool.status == STATUS_PAUSED}">
              <spring:message code="status.paused"/>
            </c:if>
            <c:if test="${pool.status == STATUS_WAITING}">
              <spring:message code="status.waiting"/>
            </c:if>
          </figcaption>
        </figure>
      </div>
    </div>
  </div>

  <%--  <div class="mb-4">--%>
  <%--    <div class="card shadow p-0">--%>
  <%--      <div class="card-header">--%>
  <%--        <div class="row d-flex justify-content-between align-items-center">--%>
  <%--          <div class="col-4">--%>
  <%--            <i class="fa fa-circle-info me-2"></i><spring:message code="general_information"/>--%>
  <%--          </div>--%>
  <%--        </div>--%>
  <%--      </div>--%>
  <%--      <div class="card-body">--%>
  <%--        <div class="row">--%>
  <%--          <div class="table-responsive col-md-8">--%>
  <%--            <table class="table table-striped table-borderless mb-0">--%>
  <%--              <tbody>--%>
  <%--              <tr>--%>
  <%--                <th style="width: 50%" scope="row"><spring:message code="company"/></th>--%>
  <%--                <td>--%>
  <%--                  <a href="${baseURL}companies/${pool.product.company.id}" class="text-decoration-none link-color">--%>
  <%--                    <c:out value="${pool.product.company.name}"/>--%>
  <%--                  </a>--%>
  <%--                </td>--%>
  <%--              </tr>--%>
  <%--              <tr>--%>
  <%--                <th scope="row"><spring:message code="product"/></th>--%>
  <%--                <td>--%>
  <%--                  <a href="${baseURL}products/${pool.product.id}" class="text-decoration-none link-color">--%>
  <%--                    <c:out value="${pool.product.name}"/>--%>
  <%--                  </a>--%>
  <%--                </td>--%>
  <%--              </tr>--%>
  <%--              <tr>--%>
  <%--                <th scope="row"><spring:message code="category"/></th>--%>
  <%--                <td><spring:message code="category.${pool.product.category.name}"/></td>--%>
  <%--              </tr>--%>
  <%--              <tr>--%>
  <%--                <th scope="row"><spring:message code="location"/></th>--%>
  <%--                <td><c:out value="${pool.location.name}"/></td>--%>
  <%--              </tr>--%>
  <%--              <tr>--%>
  <%--                <th scope="row"><spring:message code="pool.minimun_quantity"/></th>--%>
  <%--                <td><c:out value="${pool.minQuantity}"/></td>--%>
  <%--              </tr>--%>
  <%--              <tr>--%>
  <%--                <th scope="row"><spring:message code="pool.products_requests_count"/></th>--%>
  <%--                <td><c:out value="${pool.productsRequestedCount}"/></td>--%>
  <%--              </tr>--%>
  <%--              <c:if test="${pool.status == STATUS_CANCELLED}">--%>
  <%--                <tr>--%>
  <%--                  <th scope="row"><spring:message code="status"/></th>--%>
  <%--                  <td><span class="text-danger fw-bold" style="text-transform: uppercase"><spring:message--%>
  <%--                    code="status.cancelled"/></span></td>--%>
  <%--                </tr>--%>
  <%--              </c:if>--%>
  <%--              <c:if test="${pool.status == STATUS_DELIVERING}">--%>
  <%--                <tr>--%>
  <%--                  <th scope="row"><spring:message code="status"/></th>--%>
  <%--                  <td><span class="text-warning fw-bold" style="text-transform: uppercase"><spring:message--%>
  <%--                    code="status.delivering"/></span></td>--%>
  <%--                </tr>--%>
  <%--              </c:if>--%>
  <%--              <c:if test="${pool.status == STATUS_FINISHED}">--%>
  <%--                <tr>--%>
  <%--                  <th scope="row"><spring:message code="status"/></th>--%>
  <%--                  <td><span class="text-secondary fw-bold" style="text-transform: uppercase"><spring:message--%>
  <%--                    code="status.finished"/></span></td>--%>
  <%--                </tr>--%>
  <%--              </c:if>--%>
  <%--              <c:if test="${pool.status == STATUS_PAUSED}">--%>
  <%--                <tr>--%>
  <%--                  <th scope="row"><spring:message code="status"/></th>--%>
  <%--                  <td><span class="text-info fw-bold" style="text-transform: uppercase"><spring:message--%>
  <%--                    code="status.paused"/></span></td>--%>
  <%--                </tr>--%>
  <%--              </c:if>--%>
  <%--              <c:if test="${pool.status == STATUS_WAITING}">--%>
  <%--                <tr>--%>
  <%--                  <th scope="row"><spring:message code="status"/></th>--%>
  <%--                  <td><span class="text-success fw-bold" style="text-transform: uppercase"><spring:message--%>
  <%--                    code="status.waiting"/></span></td>--%>
  <%--                </tr>--%>
  <%--              </c:if>--%>

  <%--              </tbody>--%>
  <%--            </table>--%>
  <%--            <c:if test="${auth_user == null}">--%>
  <%--              <div class="d-grid mt-4">--%>
  <%--                <a href="${baseURL}login" class="btn btn-primary button-color">--%>
  <%--                  <i class="fa fa-right-to-bracket me-2"></i><spring:message code="make_your_request"/>--%>
  <%--                </a>--%>
  <%--              </div>--%>
  <%--            </c:if>--%>
  <%--            <c:if--%>
  <%--              test="${auth_user != null && auth_user.company == null && pool.status == STATUS_WAITING}">--%>
  <%--              <div class="d-grid mt-4">--%>
  <%--                <button type="button" class="btn btn-primary button-color" data-bs-toggle="modal"--%>
  <%--                        data-bs-target="#request-interaction">--%>
  <%--                  <c:if test="${request != null}">--%>
  <%--                    <i class="fa fa-edit me-2"></i><spring:message code="edit_your_request"/>--%>
  <%--                  </c:if>--%>
  <%--                  <c:if test="${request == null}">--%>
  <%--                    <i class="fa fa-right-to-bracket me-2"></i><spring:message code="make_your_request"/>--%>
  <%--                  </c:if>--%>
  <%--                </button>--%>

  <%--                <c:if test="${request != null}">--%>
  <%--                  <button type="button" class="btn btn-danger mt-2" data-bs-toggle="modal"--%>
  <%--                          data-bs-target="#request-deletion">--%>
  <%--                    <i class="fa fa-trash me-2"></i><spring:message code="delete_request"/>--%>
  <%--                  </button>--%>
  <%--                </c:if>--%>
  <%--              </div>--%>
  <%--            </c:if>--%>
  <%--          </div>--%>

  <%--          <div class="d-none d-md-flex align-items-center justify-content-center col-md-4">--%>
  <%--            <c:if test="${pool.product.imageId != null}">--%>
  <%--              <img src="${baseURL}images/${pool.product.imageId}" class="card-img-bottom rounded"--%>
  <%--                   style="height: 200px; object-fit: cover" alt="Company Image">--%>
  <%--            </c:if>--%>
  <%--            <c:if test="${pool.product.imageId == null}">--%>
  <%--              <img src="${baseURL}media/business.svg" class="card-img-bottom rounded"--%>
  <%--                   style="height: 200px; object-fit: cover" alt="Company Image">--%>
  <%--            </c:if>--%>
  <%--          </div>--%>
  <%--        </div>--%>
  <%--      </div>--%>
  <%--    </div>--%>
  <%--  </div>--%>

  <!-- POOL STATUS: 0 WAITING, 1 DELIVERING, 2 PAUSED, 3 CANCELLED, 4 FINISHED -->
  <!-- REQUEST STATUS: 0 PENDING, 1 ACCEPTED, 2 REJECTED, 3 DELIVERED -->

  <c:if test="${auth_user != null && auth_user.company != null && auth_user.company.id == pool.product.company.id}">
    <div class="card">
      <ul class="nav nav-tabs" id="myTab" role="tablist">
        <c:if test="${pool.status == STATUS_WAITING || pool.status == STATUS_PAUSED}">
          <li class="nav-item" role="presentation">
            <button class="nav-link active" id="pending-tab" data-bs-toggle="tab" data-bs-target="#pending-tab-pane"
                    type="button" role="tab">Pending
            </button>
          </li>
          <li class="nav-item" role="presentation">
            <button class="nav-link" id="accepted-tab" data-bs-toggle="tab" data-bs-target="#accepted-tab-pane"
                    type="button" role="tab">Accepted
            </button>
          </li>
        </c:if>
        <c:if test="${pool.status == STATUS_DELIVERING}">
          <li class="nav-item active" role="presentation">
            <button class="nav-link <c:if test="${pool.status == STATUS_DELIVERING}"> active </c:if>"
                    id="undelivered-tab" data-bs-toggle="tab" data-bs-target="#undelivered-tab-pane"
                    type="button" role="tab">Undelivered
            </button>
          </li>
        </c:if>
        <c:if test="${pool.status == STATUS_DELIVERING || pool.status == STATUS_FINISHED}">
          <li class="nav-item" role="presentation">
            <button class="nav-link <c:if test="${pool.status == STATUS_FINISHED}"> active </c:if>" id="delivered-tab"
                    data-bs-toggle="tab" data-bs-target="#delivered-tab-pane"
                    type="button" role="tab">Delivered
            </button>
          </li>
        </c:if>
        <li class="nav-item" role="presentation">
          <button class="nav-link <c:if test="${pool.status == STATUS_CANCELLED}"> active </c:if>" id="rejected-tab"
                  data-bs-toggle="tab" data-bs-target="#rejected-tab-pane"
                  type="button" role="tab">Rejected
          </button>
        </li>
      </ul>
      <div class="tab-content" id="myTabContent">
        <c:if test="${pool.status == STATUS_WAITING || pool.status == STATUS_PAUSED}">
          <c:set var="poolStatus" value="${0}"/>
          <div class="tab-pane fade show active py-2 px-4" id="pending-tab-pane" role="tabpanel" tabindex="0">
            <c:set var="requestStatus" value="${0}"/>
            <c:set var="requestList" value="${pendingRequests}"/>
            <%@ include file="/templates/show_requests.jsp" %>
          </div>
          <div class="tab-pane fade py-2 px-4" id="accepted-tab-pane" role="tabpanel" tabindex="0">
            <c:set var="poolStatus" value="${0}"/>
            <c:set var="requestStatus" value="${1}"/>
            <c:set var="requestList" value="${acceptedRequests}"/>
            <%@ include file="/templates/show_requests.jsp" %>
          </div>
        </c:if>
        <c:if test="${pool.status == STATUS_DELIVERING}">
          <div class="tab-pane fade show active py-2 px-4" id="undelivered-tab-pane" role="tabpanel" tabindex="0">
            <c:set var="poolStatus" value="${1}"/>
            <c:set var="requestStatus" value="${1}"/>
            <c:set var="requestList" value="${acceptedRequests}"/>
            <%@ include file="/templates/show_requests.jsp" %>
          </div>
          <div class="tab-pane fade py-2 px-4" id="delivered-tab-pane" role="tabpanel" tabindex="0">
            <c:set var="poolStatus" value="${1}"/>
            <c:set var="requestStatus" value="${3}"/>
            <c:set var="requestList" value="${deliveredRequests}"/>
            <%@ include file="/templates/show_requests.jsp" %>
          </div>
        </c:if>
        <c:if test="${pool.status == STATUS_FINISHED}">
          <div class="tab-pane fade show active py-2 px-4" id="delivered-tab-pane" role="tabpanel" tabindex="0">
            <c:set var="poolStatus" value="${4}"/>
            <c:set var="requestStatus" value="${3}"/>
            <c:set var="requestList" value="${deliveredRequests}"/>
            <%@ include file="/templates/show_requests.jsp" %>
          </div>
        </c:if>
        <div class="tab-pane fade py-2 px-4 <c:if test="${pool.status == STATUS_CANCELLED}">show active</c:if>"
             id="rejected-tab-pane" role="tabpanel" tabindex="0">
          <c:set var="requestStatus" value="${2}"/>
          <c:set var="requestList" value="${rejectedRequests}"/>
          <%@ include file="/templates/show_requests.jsp" %>
        </div>
      </div>
    </div>
  </c:if>
</div>
<%--TODO: PAGINTOR FOR REQUESTS--%>
</body>
</html>
