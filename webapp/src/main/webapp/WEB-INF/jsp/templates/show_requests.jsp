<%@ page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="row mb-4">
  <c:if test="${empty requestList.list}">
    <div class="col-12 text-center">
      <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;"
           alt="Empty list">
    </div>
  </c:if>

  <!-- POOL STATUS: 0 AVAILABLE, 1 DELIVERING, 2 PAUSED, 3 CANCELLED, 4 FINISHED -->
  <!-- REQUEST STATUS: 0 PENDING, 1 ACCEPTED, 2 REJECTED, 3 DELIVERED -->

  <c:if test="${not empty requestList.list}">
    <div class="table-responsive">
      <table class="table">
        <thead>
        <tr>
          <th scope="col">#</th>
          <th scope="col"><spring:message htmlEscape="true" code="email"/></th>
          <th scope="col"><spring:message htmlEscape="true" code="name"/></th>
          <th scope="col"><spring:message htmlEscape="true" code="block_status"/></th>
          <th scope="col"><spring:message htmlEscape="true" code="quantity"/></th>
          <th scope="col"><spring:message htmlEscape="true" code="price"/></th>
          <c:if test="${pool.downPayment != 0}">
            <th scope="col"><spring:message htmlEscape="true" code="down_payment"/></th>
            <th scope="col"><spring:message htmlEscape="true" code="receipt"/></th>
          </c:if>
          <c:if test="${poolStatus == 1 || poolStatus == 4}">
            <th scope="col"><spring:message htmlEscape="true" code="final_payment"/></th>
            <th scope="col"><spring:message htmlEscape="true" code="receipt"/></th>
          </c:if>
          <th scope="col" class="col-1"><spring:message htmlEscape="true" code="actions"/></th>
        </tr>
        </thead>
        <tbody class="table-group-divider">
        <c:set var="counter" value="${1}"/>
        <c:forEach items="${requestList.list}" var="request">

          <%--  MODAL: Cancel Request  --%>
          <c:if test="${requestStatus == 0 && poolStatus == 0}">
            <div class="modal fade" id="request<c:out value="${request.id}"/>_cancel" tabindex="-1" aria-hidden="true">
              <div class="modal-dialog">
                <div class="modal-content">
                  <div class="modal-header">
                    <h1 class="modal-title fs-5"><spring:message htmlEscape="true" code="reject_request"/></h1>
                    <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                  </div>
                  <form action="${baseURL}requests/${request.id}/reject" method="post">
                    <div class="modal-body">
                      <div class="alert alert-warning">
                        <i class="fa fa-exclamation-triangle me-2"></i><spring:message htmlEscape="true" code="reject_request_confirmation"/>
                      </div>
                    </div>
                    <div class="modal-footer">
                      <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">
                        <i class="fa fa-close me-2"></i><spring:message htmlEscape="true" code="back"/>
                      </button>
                      <button class="btn btn-danger">
                        <i class="fa fa-ban me-2"></i><spring:message htmlEscape="true" code="reject"/>
                      </button>
                    </div>
                  </form>
                </div>
              </div>
            </div>
          </c:if>

          <%--  MODAL: Unaccept Request  --%>
          <c:if test="${requestStatus == 1 && poolStatus == 0}">
            <div class="modal fade" id="request<c:out value="${request.id}"/>_unaccept" tabindex="-1" aria-hidden="true">
              <div class="modal-dialog">
                <div class="modal-content">
                  <div class="modal-header">
                    <h1 class="modal-title fs-5"><spring:message htmlEscape="true" code="unaccept_request"/></h1>
                    <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                  </div>
                  <form action="${baseURL}requests/${request.id}/await" method="post">
                    <div class="modal-body">
                      <div class="alert alert-warning">
                        <i class="fa fa-exclamation-triangle me-2"></i><spring:message htmlEscape="true" code="unaccept_request_confirmation"/>
                      </div>
                    </div>
                    <div class="modal-footer">
                      <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">
                        <i class="fa fa-close me-2"></i><spring:message htmlEscape="true" code="back"/>
                      </button>
                      <button type="submit" class="btn btn-danger">
                        <i class="fa fa-rotate-left me-2"></i><spring:message htmlEscape="true" code="unaccept"/>
                      </button>
                    </div>
                  </form>
                </div>
              </div>
            </div>
          </c:if>

          <%--  MODAL: Undeliver Request  --%>
          <c:if test="${requestStatus == 3 && poolStatus == 1}">
            <div class="modal fade" id="request<c:out value="${request.id}"/>_undeliver" tabindex="-1" aria-hidden="true">
              <div class="modal-dialog">
                <div class="modal-content">
                  <div class="modal-header">
                    <h1 class="modal-title fs-5"><spring:message htmlEscape="true" code="undeliver_request"/></h1>
                    <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                  </div>
                  <form action="${baseURL}requests/${request.id}/accept" method="post">
                    <div class="modal-body">
                      <div class="alert alert-warning">
                        <i class="fa fa-exclamation-triangle me-2"></i><spring:message htmlEscape="true" code="undeliver_request_confirmation"/>
                      </div>
                    </div>
                    <div class="modal-footer">
                      <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">
                        <i class="fa fa-close me-2"></i><spring:message htmlEscape="true" code="back"/>
                      </button>
                      <button type="submit" class="btn btn-danger">
                        <i class="fa fa-rotate-left me-2"></i><spring:message htmlEscape="true" code="undo_deliver"/>
                      </button>
                    </div>
                  </form>
                </div>
              </div>
            </div>
          </c:if>

          <tr>
            <th scope="row" class="align-middle"><c:out value="${counter}"/></th>
            <td class="align-middle"><c:out value="${request.user.email}"/></td>
            <td class="align-middle"><c:out value="${request.user.firstName} ${request.user.lastName}"/></td>
            <td class="align-middle">
              <c:if test="${not request.user.isBlocked}">
                <c:if test="${request.user.blockLevel == 0}">
                  <div class="text-success">
                    <spring:message htmlEscape="true" code="never_been_blocked"/>
                  </div>
                </c:if>

                <c:if test="${request.user.blockLevel != 0}">
                  <div class="text-<c:if test="${request.user.blockLevel == 3}">warning</c:if><c:if test="${request.user.blockLevel != 3}">info</c:if>">
                    <spring:message htmlEscape="true" code="times_blocked" arguments="${request.user.blockLevel}"/>
                  </div>
                </c:if>
              </c:if>

              <c:if test="${request.user.isBlocked}">
                <c:if test="${request.user.blockLevel == 4}">
                  <div class="text-danger">
                    <spring:message htmlEscape="true" code="blocked_permanently"/>
                  </div>
                </c:if>

                <c:if test="${request.user.blockLevel != 4}">
                  <div class="text-danger">
                    <spring:message htmlEscape="true" code="currently_blocked"/>
                  </div>
                </c:if>
              </c:if>
            </td>
            <td class="align-middle"><c:out value="${request.quantity}"/></td>
            <td class="align-middle"><fmt:formatNumber value="${request.quantity * pool.price}" type="currency"/></td>
            <c:if test="${pool.downPayment != 0}">
              <td class="align-middle"><fmt:formatNumber value="${(request.quantity * pool.price) * (pool.downPayment / 100)}" type="currency"/></td>
              <td class="align-middle">
                <c:if test="${request.downPaymentDocumentId != null}">
                  <a href="${baseURL}images/${request.downPaymentDocumentId}" target="_blank" class="link-color text-decoration-none">
                    <spring:message htmlEscape="true" code="show"/>
                  </a>
                </c:if>
                <c:if test="${request.downPaymentDocumentId == null}">
                  <spring:message htmlEscape="true" code="not_uploaded"/>
                </c:if>
              </td>
            </c:if>
            <c:if test="${poolStatus == 1 || poolStatus == 4}">
              <td class="align-middle"><fmt:formatNumber value="${(request.quantity * pool.price) * (1 - (pool.downPayment / 100))}" type="currency"/></td>
              <td class="align-middle">
                <c:if test="${request.finalPaymentDocumentId != null}">
                  <a href="${baseURL}images/${request.finalPaymentDocumentId}" target="_blank" class="link-color text-decoration-none">
                    <spring:message htmlEscape="true" code="show"/>
                  </a>
                </c:if>
                <c:if test="${request.finalPaymentDocumentId == null}">
                  <spring:message htmlEscape="true" code="not_uploaded"/>
                </c:if>
              </td>
            </c:if>
            <td class="align-middle">
              <div class="d-flex gap-2 justify-content-between align-items-center">
              <c:if test="${requestStatus == 0}">
                <!-- Aceptar/Rechazar -->
                <c:if test="${(pool.downPayment == 0 || request.downPaymentDocumentId != null) && not request.user.isBlocked}">
                  <form action="${baseURL}requests/${request.id}/accept" method="post">
                    <button type="submit" class="btn btn-warning" title="<spring:message htmlEscape="true" code="accept"/>"><i class="fa fa-clipboard-check"></i></button>
                  </form>
                </c:if>
                <c:if test="${pool.downPayment != 0 && request.downPaymentDocumentId == null}">
                  <div title="<spring:message htmlEscape="true" code="needs_down_payment"/>">
                    <button type="button" class="btn button-color disabled"><i class="fa fa-clipboard-check"></i></button>
                  </div>
                </c:if>
                <button type="button" class="btn btn-danger" data-bs-toggle="modal" data-bs-target="#request<c:out value="${request.id}"/>_cancel" title="<spring:message htmlEscape="true" code="reject"/>">
                  <i class="fa fa-ban"></i>
                </button>
              </c:if>
              <c:if test="${requestStatus == 1}">
                <c:if test="${poolStatus == 0}">
                  <!-- Desaceptar -->
                  <button type="button" class="btn btn-danger" data-bs-toggle="modal" data-bs-target="#request<c:out value="${request.id}"/>_unaccept" title="<spring:message htmlEscape="true" code="unaccept"/>">
                    <i class="fa fa-rotate-left"></i>
                  </button>
                </c:if>
                <c:if test="${poolStatus == 1}">
                  <!-- Entregar -->
                  <c:if test="${request.finalPaymentDocumentId != null}">
                    <form action="${baseURL}requests/${request.id}/deliver" method="post">
                      <button type="submit" class="btn btn-success" title="<spring:message htmlEscape="true" code="deliver"/>"><i class="fa fa-truck-ramp-box"></i></button>
                    </form>
                  </c:if>
                  <c:if test="${request.finalPaymentDocumentId == null}">
                    <div title="<spring:message htmlEscape="true" code="needs_final_payment"/>">
                      <button type="button" class="btn button-color disabled"><i class="fa fa-truck-ramp-box"></i></button>
                    </div>
                  </c:if>
                </c:if>
              </c:if>
              <c:if test="${requestStatus == 2}">
                <!-- Sin acción -->
                <i class="fa fa-xmark text-danger"></i>
              </c:if>
              <c:if test="${requestStatus == 3}">
                <c:if test="${poolStatus == 1}">
                  <!-- Desentregar -->
                  <button type="button" class="btn btn-danger" data-bs-toggle="modal" data-bs-target="#request<c:out value="${request.id}"/>_undeliver" title="<spring:message htmlEscape="true" code="undo_deliver"/>">
                    <i class="fa fa-rotate-left"></i>
                  </button>
                </c:if>
                <c:if test="${poolStatus == 4}">
                  <!-- Sin acción -->
                  <i class="fa fa-check text-success"></i>
                </c:if>
              </c:if>
                <a href="${baseURL}report/${request.user.id}?nexturl=pools/${pool.id}" class="btn btn-dark d-block" title="<spring:message htmlEscape="true" code="report_user"/>">
                  <i class="fa fa-user-slash"></i>
                </a>
              </div>
            </td>
          </tr>
          <c:set var="counter" value="${counter + 1}"/>
        </c:forEach>
        </tbody>
      </table>
    </div>

    <c:set var="paginator" value="${requestList}" scope="request"/>
    <%@ include file="/WEB-INF/jsp/templates/page_navigator.jsp" %>
  </c:if>
</div>