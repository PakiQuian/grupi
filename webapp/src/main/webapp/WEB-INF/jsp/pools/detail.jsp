<%@ page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html>
<c:set var="title" value="pools.detail"/>
<%@ include file="/WEB-INF/jsp/templates/head.jsp" %>
<body>

<div class="container">
  <%@ include file="/WEB-INF/jsp/templates/messages.jsp" %>

  <%-- MODAL: Delete Request--%>
  <c:if test="${request != null}">
    <div class="modal fade" id="request_deletion" tabindex="-1" aria-hidden="true">
      <div class="modal-dialog">
        <div class="modal-content">
          <div class="modal-header">
            <h1 class="modal-title fs-5"><spring:message htmlEscape="true" code="delete_request"/></h1>
            <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
          </div>
          <form action="${baseURL}requests/${request.id}/delete" method="post">
            <div class="modal-body">
              <div class="alert alert-warning">
                <i class="fa fa-exclamation-triangle me-2"></i><spring:message htmlEscape="true" code="delete_request_confirmation"/>
              </div>
            </div>
            <div class="modal-footer">
              <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">
                <i class="fa fa-close me-2"></i><spring:message htmlEscape="true" code="cancel"/>
              </button>
              <button class="btn btn-danger">
                <i class="fa fa-trash me-2"></i><spring:message htmlEscape="true" code="delete"/>
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </c:if>

  <!-- MODAL: Cancel Pool -->
  <c:if test="${current_user != null && current_user.company != null && current_user.company.id == pool.product.company.id && (pool.status == pool_status[0] || pool.status == pool_status[2]) && pool.acceptedRequestsCount == 0 && pool.deliveredRequestsCount == 0}">
    <div class="modal fade" id="pool_deletion" tabindex="-1" aria-hidden="true">
      <div class="modal-dialog">
        <div class="modal-content">
          <div class="modal-header">
            <h1 class="modal-title fs-5"><spring:message htmlEscape="true" code="delete_pool"/></h1>
            <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
          </div>
          <form action="${baseURL}pools/${pool.id}/cancel" method="post">
            <div class="modal-body">
              <div class="alert alert-warning">
                <i class="fa fa-exclamation-triangle me-2"></i><spring:message htmlEscape="true" code="delete_pool_confirmation"/>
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
  </c:if>

  <%--  BUTTONS --%>
  <c:if test="${current_user != null && current_user.company != null && current_user.company.id == pool.product.company.id}">
    <div class="row justify-content-evenly mb-3">
      <c:if test="${pool.status == pool_status[0] || pool.status == pool_status[2]}">
        <div class="col">
          <div class="d-grid">
            <a href="${baseURL}pools/${pool.id}/edit?nexturl=pools/${pool.id}" class="btn btn-primary button-color d-block mb-2 w-100 shadow">
              <i class="fa fa-pencil me-2"></i><spring:message htmlEscape="true" code="edit"/>
            </a>
          </div>
        </div>
        <c:if test="${pool.status == pool_status[0]}">
          <div class="col">
            <form action="${baseURL}pools/${pool.id}/pause" method="post">
              <div class="d-grid">
                <button type="submit" class="btn btn-info shadow">
                  <i class="fa fa-pause me-2"></i><spring:message htmlEscape="true" code="pause"/>
                </button>
              </div>
            </form>
          </div>
        </c:if>
        <c:if test="${pool.status == pool_status[2]}">
          <div class="col">
            <form action="${baseURL}pools/${pool.id}/await" method="post">
              <div class="d-grid">
                <button type="submit" class="btn btn-info shadow">
                  <i class="fa fa-play me-2"></i><spring:message htmlEscape="true" code="resume"/>
                </button>
              </div>
            </form>
          </div>
        </c:if>
        <c:if test="${pool.acceptedRequestsSum >= pool.minQuantity}">
          <div class="col">
            <form action="${baseURL}pools/${pool.id}/deliver" method="post">
              <div class="d-grid">
                <button type="submit" class="btn btn-warning shadow">
                  <i class="fa fa-truck me-2"></i><spring:message htmlEscape="true" code="start_delivery"/>
                </button>
              </div>
            </form>
          </div>
        </c:if>
        <c:if test="${pool.acceptedRequestsCount == 0 && pool.deliveredRequestsCount == 0}">
          <div class="col">
            <div class="d-grid">
              <button type="button" class="btn btn-danger shadow" data-bs-toggle="modal" data-bs-target="#pool_deletion">
                <i class="fa fa-trash me-2"></i><spring:message htmlEscape="true" code="cancel"/>
              </button>
            </div>
          </div>
        </c:if>
      </c:if>
      <c:if test="${pool.status == pool_status[1] && pool.acceptedRequestsCount == 0}">
        <div class="col">
          <form action="${baseURL}pools/${pool.id}/finish" method="post">
            <div class="d-grid">
              <button type="submit" class="btn btn-primary button-color shadow">
                <i class="fa fa-flag-checkered me-2"></i><spring:message htmlEscape="true" code="pool.finish"/>
              </button>
            </div>
          </form>
        </div>
      </c:if>
    </div>
  </c:if>

  <%--  CARD  --%>
  <div class="row d-flex justify-content-evenly my-4">
    <div class="col-6">
      <div class="card shadow">
        <div class="card-body">
          <div class="mb-3">
            <div class="d-flex justify-content-between mt-1 me-1">
              <h2 class="card-title">
                <a href="${baseURL}products/${pool.product.id}" class="text-decoration-none link-color">
                  <c:out value="${pool.product.name}"/>
                </a>
              </h2>

              <a href="${baseURL}companies/${pool.product.company.id}" class="btn btn-light rounded-pill company-pill">
                <c:if test="${pool.product.company.documentId == null}">
                  <img src="${baseURL}media/business.svg" width="30" height="30" class="d-inline-block align-text-top" alt="Company Image">
                </c:if>
                <c:if test="${pool.product.company.documentId != null}">
                  <img src="${baseURL}images/${pool.product.company.documentId}" style="object-fit: cover" alt="logo" width="30" height="30" class="d-inline-block align-text-top rounded-circle p-1">
                </c:if>
                <span class="align-middle fw-bold"><c:out value="${pool.product.company.name}"/></span>
              </a>
            </div>
            <h4><fmt:formatNumber value="${pool.price}" type="currency"/></h4>
          </div>
          <div class="mt-1 text-muted">
            <spring:message htmlEscape="true" code="category"/>: <a href="${baseURL}pools?category_id=${pool.product.category.id}" class="link-color text-decoration-none"><spring:message htmlEscape="true" code="category.${pool.product.category.name}"/></a>
          </div>
          <div class="mt-1 text-muted">
            <spring:message htmlEscape="true" code="location"/>:
            <a href="${baseURL}pools?location_id=${pool.location.id}" class="link-color text-decoration-none">
              <c:if test="${pool.location.id == 1}">
                <spring:message htmlEscape="true" code="location.Desconocido"/>
              </c:if>
              <c:if test="${pool.location.id != 1}">
                <c:out value="${pool.location.name}"/>
              </c:if>
            </a>
          </div>
          <div class="mt-1 text-muted">
            <spring:message htmlEscape="true" code="created_at"/>: <fmt:formatDate value="${pool.createdAt}"/>
          </div>
          <c:if test="${pool.downPayment == 0}">
            <div class="mt-1 text-muted">
              <spring:message htmlEscape="true" code="no_down_payment_needed"/>
            </div>
          </c:if>
          <c:if test="${pool.downPayment != 0}">
            <div class="mt-1 text-muted">
              <spring:message htmlEscape="true" code="down_payment"/>: <c:out value="${pool.downPayment}"/>%
            </div>
          </c:if>

          <div class="mt-3"><c:out value="${pool.product.description}"/></div>

          <c:set var="total" scope="session" value="${pool.pendingRequestsSum + pool.acceptedRequestsCount + pool.deliveredRequestsSum > pool.minQuantity ? pool.pendingRequestsSum + pool.acceptedRequestsCount + pool.deliveredRequestsSum : pool.minQuantity}"/>
          <c:set var="pendingPercentage" scope="session" value="${pool.pendingRequestsSum * 100 / total}"/>
          <c:set var="acceptedPercentage" scope="session" value="${(pool.acceptedRequestsSum + pool.deliveredRequestsSum) * 100 / total}"/>

          <div class="mt-4 mb-2">
            <div class="progress" title="<spring:message htmlEscape="true" code="pool_bar_description"/>">
              <div class="progress-bar
                  <c:if test="${acceptedPercentage < 15}">bg-danger</c:if>
                  <c:if test="${acceptedPercentage >= 15 && acceptedPercentage < 50}">bg-warning</c:if>
                  <c:if test="${acceptedPercentage >= 50}">bg-success</c:if>" role="progressbar" style="width: ${acceptedPercentage}%;">
              </div>
              <div class="progress-bar bg-requests" style="width: ${pendingPercentage}%;"></div>
            </div>
            <p class="text-center text-muted mb-0" title="<spring:message htmlEscape="true" code="pool_bar_description"/>" style="-webkit-user-select: none; -ms-user-select: none; user-select: none; cursor: default">
              <c:out value="${pool.acceptedRequestsSum + pool.deliveredRequestsSum}"/> / <c:out value="${pool.pendingRequestsSum + pool.acceptedRequestsSum + pool.deliveredRequestsSum}"/> / <c:out value="${pool.minQuantity}"/>
            </p>
          </div>
          <c:if test="${current_user == null}">
            <div class="d-grid">
              <a class="btn btn-primary button-color" href="${baseURL}login">
                <i class="fa fa-right-to-bracket me-2"></i><spring:message htmlEscape="true" code="make_your_request"/>
              </a>
            </div>
          </c:if>
        </div>
      </div>

      <c:if test="${current_user != null && !current_user.admin && current_user.company == null && (request != null || pool.status == pool_status[0])}">
        <div class="card shadow mt-3">
          <div class="card-body">
            <c:if test="${request == null}">
              <h3 class="card-title logo-color">
                <spring:message htmlEscape="true" code="make_your_request"/>
              </h3>

              <c:if test="${!current_user.validated}">
                <div class="alert alert-warning mb-2">
                  <div class="text-center">
                    <i class="fa fa-exclamation-triangle me-2"></i><span class="fw-bold"><spring:message htmlEscape="true" code="warning"/></span>
                  </div>
                  <spring:message htmlEscape="true" code="validated_account_required"/>
                </div>
              </c:if>

              <c:if test="${pool.downPayment != 0}">
                <div class="alert alert-warning">
                  <div class="text-center">
                    <i class="fa fa-exclamation-triangle me-2"></i><span class="fw-bold"><spring:message htmlEscape="true" code="warning"/></span>
                  </div>
                  <spring:message htmlEscape="true" code="down_payment_warning" arguments="${pool.downPayment}"/>
                </div>
              </c:if>

              <form:form modelAttribute="request_form" method="post">
                <fieldset>
                  <div class="mb-3">
                    <form:label path="quantity" cssClass="form-label"><spring:message htmlEscape="true" code="quantity"/></form:label>
                    <div class="input-group">
                      <span class="input-group-text"><i class="fa fa-layer-group"></i></span>
                      <form:input path="quantity" min="1" type="number" cssClass="form-control" value="1" required="required" disabled="${!current_user.validated}"/>
                      <div class="input-group-text">
                        <spring:message htmlEscape="true" code="total"/>: $<span id="total"><fmt:formatNumber minFractionDigits="0" value="${pool.price}"/></span>
                      </div>
                    </div>
                    <form:errors path="quantity" cssClass="text-danger" element="p"/>
                  </div>

                  <c:if test="${pool.downPayment != 0}">
                    <div class="mb-3">
                      <span class="fw-bold"><spring:message htmlEscape="true" code="down_payment_to_pay"/>:</span> $<span id="down-payment"><fmt:formatNumber minFractionDigits="0" value="${(pool.price * pool.downPayment / 100)}"/></span>
                    </div>
                  </c:if>

                  <div class="d-grid">
                    <button class="btn btn-primary button-color <c:if test="${!current_user.validated}">disabled</c:if>">
                      <i class="fa fa-right-to-bracket me-2"></i><spring:message htmlEscape="true" code="make_your_request"/>
                    </button>
                  </div>
                </fieldset>
              </form:form>

              <script>
                  const quantityInput = document.querySelector('input[name="quantity"]');
                  const total = document.querySelector('#total');
                  <c:if test="${pool.downPayment != 0}">
                      const downPayment = document.querySelector('#down-payment');
                  </c:if>

                  quantityInput.addEventListener('input', () => {
                      const quantity = quantityInput.value;
                      if (quantity === '') {
                          total.textContent = '0';
                          <c:if test="${pool.downPayment != 0}">
                              downPayment.textContent = '0';
                          </c:if>
                          return;
                      }
                      total.textContent = `\${(quantity * ${pool.price}).toLocaleString()}`;
                      <c:if test="${pool.downPayment != 0}">
                          downPayment.textContent = `\${((quantity * ${pool.price}) * (${pool.downPayment} / 100)).toLocaleString()}`;
                      </c:if>
                  });
              </script>
            </c:if>

            <c:if test="${request != null}">
              <div class="mb-3">

                <div class="d-flex justify-content-between mt-1 me-1">
                  <h3 class="card-title logo-color">
                    <spring:message htmlEscape="true" code="you_requested" arguments="${request.quantity}"/>
                  </h3>
                  <c:if test="${(pool.status == pool_status[0] || pool.status == pool_status[2]) && request.status == request_status[0]}">
                    <button type="button" class="btn btn-danger" data-bs-toggle="modal" data-bs-target="#request_deletion">
                      <i class="fa fa-trash"></i>
                    </button>
                  </c:if>
                </div>

                <h4 class="pt-2">
                  <spring:message htmlEscape="true" code="total_price"/> <fmt:formatNumber type="currency" value="${request.quantity * pool.price}"/>
                </h4>
                <h5 class="pt-2">
                <c:if test="${pool.downPayment != 0}">
                  <span class="text-muted">
                    <spring:message htmlEscape="true" code="down_payment"/>: <fmt:formatNumber type="currency" value="${(request.quantity * pool.price) * (pool.downPayment / 100)}"/>
                  </span>
                </c:if>
                </h5>
                <h5>
                  <span class="text-muted">
                    <spring:message htmlEscape="true" code="final_payment"/>: <fmt:formatNumber type="currency" value="${(request.quantity * pool.price) * (1-(pool.downPayment / 100))}"/>
                  </span>
                </h5>
                <c:if test="${(request.status == request_status[0] && pool.downPayment != 0 && request.downPaymentDocumentId == null) || (request.status == request_status[1] && pool.status == pool_status[1] && request.finalPaymentDocumentId == null)}">
                  <span class="text-secondary fw-bold">
                    <spring:message htmlEscape="true" code="company_cbu" arguments="${pool.product.company.cbu}"/>
                  </span>
                </c:if>
              </div>

              <div class="mb-1">
                <span class="text-muted"><spring:message htmlEscape="true" code="status"/>:</span>
                <c:if test="${request.status == request_status[0]}">
                  <c:if test="${pool.downPayment != 0 && request.downPaymentDocumentId == null}">
                    <span class="text-secondary fw-bold" style="text-transform: uppercase">
                      <spring:message htmlEscape="true" code="status.pending_down_payment"/>
                    </span>
                  </c:if>
                  <c:if test="${pool.downPayment == 0 || request.downPaymentDocumentId != null}">
                    <span class="text-secondary fw-bold" style="text-transform: uppercase">
                      <spring:message htmlEscape="true" code="status.pending"/>
                    </span>
                  </c:if>
                </c:if>

                <c:if test="${request.status == request_status[1]}">
                  <c:if test="${pool.status == pool_status[0]}">
                    <span class="text-info fw-bold" style="text-transform: uppercase">
                      <spring:message htmlEscape="true" code="status.accepted"/>
                    </span>
                  </c:if>
                  <c:if test="${pool.status == pool_status[1]}">
                    <c:if test="${request.finalPaymentDocumentId == null}">
                      <span class="text-info fw-bold" style="text-transform: uppercase">
                        <spring:message htmlEscape="true" code="status.pending_final_payment"/>
                      </span>
                    </c:if>
                    <c:if test="${request.finalPaymentDocumentId != null}">
                      <span class="text-info fw-bold" style="text-transform: uppercase">
                        <spring:message htmlEscape="true" code="status.not_delivered"/>
                      </span>
                    </c:if>
                  </c:if>
                </c:if>

                <c:if test="${request.status == request_status[3]}">
                  <span class="text-success fw-bold" style="text-transform: uppercase">
                    <spring:message htmlEscape="true" code="status.delivered"/>
                  </span>
                </c:if>
                <c:if test="${request.status == request_status[2]}">
                  <span class="text-danger fw-bold" style="text-transform: uppercase">
                    <spring:message htmlEscape="true" code="status.rejected"/>
                  </span>
                </c:if>
              </div>

              <c:if test="${request.downPaymentDocumentId != null}">
                <div>
                  <span class="text-muted"><spring:message htmlEscape="true" code="down_payment"/>:</span>
                  <a href="${baseURL}images/${request.downPaymentDocumentId}" target="_blank" class="text-decoration-none link-color">
                    <spring:message htmlEscape="true" code="show"/>
                  </a>
                </div>
              </c:if>

              <c:if test="${request.finalPaymentDocumentId != null}">
                <div class="mt-1">
                  <span class="text-muted"><spring:message htmlEscape="true" code="final_payment"/>:</span>
                  <a href="${baseURL}images/${request.finalPaymentDocumentId}" target="_blank" class="text-decoration-none link-color">
                    <spring:message htmlEscape="true" code="show"/>
                  </a>
                </div>
              </c:if>

              <div class="row justify-content-evenly mt-3">
                <c:if test="${pool.downPayment != 0 && request.downPaymentDocumentId == null}">
                  <div class="col">
                    <div class="d-grid">
                      <a href="${baseURL}requests/${request.id}/upload_down_payment" class="btn btn-warning">
                        <i class="fa fa-upload me-2"></i><spring:message htmlEscape="true" code="upload_down_payment_receipt"/>
                      </a>
                    </div>
                  </div>
                </c:if>
                <c:if test="${pool.status == pool_status[1] && request.finalPaymentDocumentId == null}">
                  <div class="col">
                    <div class="d-grid">
                      <a href="${baseURL}requests/${request.id}/upload_final_payment" class="btn btn-warning">
                        <i class="fa fa-upload me-2"></i><spring:message htmlEscape="true" code="upload_final_payment_receipt"/>
                      </a>
                    </div>
                  </div>
                </c:if>
                <c:if test="${request.status == request_status[0] && request.downPaymentDocumentId == null}">
                  <div class="col">
                    <div class="d-grid">
                      <a href="${baseURL}requests/${request.id}/edit" class="btn btn-primary button-color">
                        <i class="fa fa-edit me-2"></i><spring:message htmlEscape="true" code="edit_request"/>
                      </a>
                    </div>
                  </div>
                </c:if>
              </div>

              <c:if test="${request.status == request_status[3] && pool.status == pool_status[4]}">
                <div class="mt-3 d-grid">
                  <a href="${baseURL}products/${pool.product.id}#reviews" class="btn btn-primary button-color">
                    <i class="fa fa-star me-2"></i><spring:message htmlEscape="true" code="your_opinion_is_important"/>
                  </a>
                </div>
              </c:if>
            </c:if>
          </div>
        </div>
      </c:if>
    </div>

    <div class="col-5 text-center">
      <div class="card shadow">
        <figure class="m-0">
          <c:if test="${pool.product.documentId != null}">
            <img src="${baseURL}images/${pool.product.documentId}" class="rounded-0 card-img-bottom rounded-top" style="height: 450px; object-fit: cover;" alt="Company Image">
          </c:if>
          <c:if test="${pool.product.documentId == null}">
            <img src="${baseURL}media/business.svg" class="card-img-bottom" style="height: 450px; object-fit: cover;" alt="Company Image">
          </c:if>
          <figcaption style="text-transform: uppercase" class="fw-bold rounded-bottom py-3
                  <c:if test="${pool.status == pool_status[0]}">status-available</c:if>
                  <c:if test="${pool.status == pool_status[2]}">status-paused</c:if>
                  <c:if test="${pool.status == pool_status[1]}">status-delivering</c:if>
                  <c:if test="${pool.status == pool_status[3]}">status-cancelled</c:if>
                  <c:if test="${pool.status == pool_status[4]}">status-finished</c:if>">
            <c:if test="${pool.status == pool_status[3]}">
              <spring:message htmlEscape="true" code="status.cancelled"/>
            </c:if>
            <c:if test="${pool.status == pool_status[1]}">
              <spring:message htmlEscape="true" code="status.delivering"/>
            </c:if>
            <c:if test="${pool.status == pool_status[4]}">
              <spring:message htmlEscape="true" code="status.finished"/>
            </c:if>
            <c:if test="${pool.status == pool_status[2]}">
              <spring:message htmlEscape="true" code="status.paused"/>
            </c:if>
            <c:if test="${pool.status == pool_status[0]}">
              <spring:message htmlEscape="true" code="status.available"/>
            </c:if>
          </figcaption>
        </figure>
      </div>
    </div>
  </div>

  <!-- POOL STATUS: 0 AVAILABLE, 1 DELIVERING, 2 PAUSED, 3 CANCELLED, 4 FINISHED -->
  <!-- REQUEST STATUS: 0 PENDING, 1 ACCEPTED, 2 REJECTED, 3 DELIVERED -->

  <c:if test="${current_user != null && current_user.company != null && current_user.company.id == pool.product.company.id}">
    <div class="card shadow" id="requests">
      <div class="card-header">
        <ul class="nav nav-tabs card-header-tabs" id="myTab" role="tablist">
          <c:if test="${pool.status == pool_status[0] || pool.status == pool_status[2]}">
            <li class="nav-item" role="presentation">
              <button class="nav-link link-color <c:if test="${param.focus == null || param.focus == 'pending'}">active</c:if>" id="pending-tab" data-bs-toggle="tab" data-bs-target="#pending-tab-pane" type="button" role="tab">
                <spring:message htmlEscape="true" code="status.pending_total" arguments="${pool.pendingRequestsCount}"/>
              </button>
            </li>
            <li class="nav-item" role="presentation">
              <button class="nav-link link-color <c:if test="${param.focus == 'accepted'}">active</c:if>" id="accepted-tab" data-bs-toggle="tab" data-bs-target="#accepted-tab-pane" type="button" role="tab">
                <spring:message htmlEscape="true" code="status.accepted_total" arguments="${pool.acceptedRequestsCount}"/>
              </button>
            </li>
          </c:if>
          <c:if test="${pool.status == pool_status[1]}">
            <li class="nav-item active" role="presentation">
              <button class="nav-link link-color <c:if test="${param.focus == null || param.focus == 'accepted'}">active</c:if>" id="undelivered-tab" data-bs-toggle="tab" data-bs-target="#undelivered-tab-pane" type="button" role="tab">
                <spring:message htmlEscape="true" code="status.not_delivered_total" arguments="${pool.acceptedRequestsCount}"/>
              </button>
            </li>
          </c:if>
          <c:if test="${pool.status == pool_status[1] || pool.status == pool_status[4]}">
            <li class="nav-item" role="presentation">
              <button class="nav-link link-color <c:if test="${(pool.status == pool_status[4] && param.focus == null) || param.focus == 'delivered'}">active</c:if>" id="delivered-tab" data-bs-toggle="tab" data-bs-target="#delivered-tab-pane" type="button" role="tab">
                <spring:message htmlEscape="true" code="status.delivered_total" arguments="${pool.deliveredRequestsCount}"/>
              </button>
            </li>
          </c:if>
          <li class="nav-item" role="presentation">
            <button class="nav-link link-color <c:if test="${pool.status == pool_status[3] || param.focus == 'rejected'}"> active </c:if>" id="rejected-tab" data-bs-toggle="tab" data-bs-target="#rejected-tab-pane" type="button" role="tab">
              <spring:message htmlEscape="true" code="status.rejected_total" arguments="${pool.rejectedRequestsCount}"/>
            </button>
          </li>
        </ul>
      </div>
      <div class="card-body p-0">
        <div class="tab-content px-4 pt-4" id="myTabContent">
          <c:set var="focus" value="requests"/>
          <c:if test="${pool.status == pool_status[0] || pool.status == pool_status[2]}">
            <c:set var="poolStatus" value="${0}"/>
            <div class="tab-pane fade <c:if test="${param.focus == null || param.focus == 'pending'}">show active</c:if>" id="pending-tab-pane" role="tabpanel" tabindex="0">
              <c:set var="requestStatus" value="${0}"/>
              <c:set var="requestList" value="${pendingRequests}"/>
              <c:set var="tab_focus" value="pending"/>
              <%@ include file="/WEB-INF/jsp/templates/show_requests.jsp" %>
            </div>

            <div class="tab-pane fade <c:if test="${param.focus == 'accepted'}">show active</c:if>" id="accepted-tab-pane" role="tabpanel" tabindex="0">
              <c:set var="requestStatus" value="${1}"/>
              <c:set var="requestList" value="${acceptedRequests}"/>
              <c:set var="tab_focus" value="accepted"/>
              <%@ include file="/WEB-INF/jsp/templates/show_requests.jsp" %>
            </div>
          </c:if>
          <c:if test="${pool.status == pool_status[1]}">
            <c:set var="poolStatus" value="${1}"/>
            <div class="tab-pane fade <c:if test="${param.focus == null || param.focus == 'accepted'}">show active</c:if>" id="undelivered-tab-pane" role="tabpanel" tabindex="0">
              <c:set var="requestStatus" value="${1}"/>
              <c:set var="requestList" value="${acceptedRequests}"/>
              <c:set var="tab_focus" value="accepted"/>
              <%@ include file="/WEB-INF/jsp/templates/show_requests.jsp" %>
            </div>

            <div class="tab-pane fade <c:if test="${param.focus == 'delivered'}">show active</c:if>" id="delivered-tab-pane" role="tabpanel" tabindex="0">
              <c:set var="requestStatus" value="${3}"/>
              <c:set var="requestList" value="${deliveredRequests}"/>
              <c:set var="tab_focus" value="delivered"/>
              <%@ include file="/WEB-INF/jsp/templates/show_requests.jsp" %>
            </div>
          </c:if>
          <c:if test="${pool.status == pool_status[4]}">
            <c:set var="poolStatus" value="${4}"/>
            <div class="tab-pane fade <c:if test="${param.focus == null || param.focus == 'delivered'}">show active</c:if>" id="delivered-tab-pane" role="tabpanel" tabindex="0">
              <c:set var="requestStatus" value="${3}"/>
              <c:set var="requestList" value="${deliveredRequests}"/>
              <c:set var="tab_focus" value="delivered"/>
              <%@ include file="/WEB-INF/jsp/templates/show_requests.jsp" %>
            </div>
          </c:if>
          <div class="tab-pane fade <c:if test="${pool.status == pool_status[3] || param.focus == 'rejected'}">show active</c:if>" id="rejected-tab-pane" role="tabpanel" tabindex="0">
            <c:set var="requestStatus" value="${2}"/>
            <c:set var="requestList" value="${rejectedRequests}"/>
            <c:set var="tab_focus" value="rejected"/>
            <%@ include file="/WEB-INF/jsp/templates/show_requests.jsp" %>
          </div>
        </div>
      </div>
    </div>
  </c:if>
</div>
</body>
</html>
