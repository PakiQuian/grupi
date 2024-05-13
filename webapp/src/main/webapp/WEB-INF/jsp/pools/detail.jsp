<%@page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<!DOCTYPE html>
<html>
<%@ include file="/templates/head.jsp" %>
<body>

<div class="container">
  <%@ include file="/templates/messages.jsp" %>

  <c:if test="${auth_user == null || auth_user.company == null || auth_user.companyId != pool.product.companyId}">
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

          <c:if test="${request != null}">
            <c:set value="${baseURL}requests/${request.id}/edit" var="action"/>
          </c:if>
          <c:if test="${request == null}">
            <c:set value="${baseURL}pools/${pool.id}/requests/create" var="action"/>
          </c:if>

          <form:form modelAttribute="request_form" action="${action}" method="post">
            <div class="modal-body">
              <div class="table-responsive">
                <table class="table table-striped table-borderless">
                  <tr>
                    <th scope="row"><spring:message code="pool.minimun_quantity"/></th>
                    <td><c:out value="${pool.minQuantity}"/></td>
                  </tr>
                  <tr>
                    <th scope="row"><spring:message code="pool.request_count"/></th>
                    <td><c:out value="${pool.requestsCount}"/></td>
                  </tr>
                  <tr>
                    <th scope="row"><spring:message code="available_items"/></th>
                    <td><c:out value="${pool.minQuantity - pool.requestsCount}"/></td>
                  </tr>
                  <c:if test="${request != null}">
                    <tr>
                      <th scope="row"><spring:message code="your_request"/></th>
                      <td><c:out value="${request.quantity}"/></td>
                    </tr>
                  </c:if>
                  <tr>
                    <th scope="row"><spring:message code="price_per_item"/></th>
                    <td>$<c:out value="${pool.product.price}"/></td>
                  </tr>
                </table>
              </div>

              <fieldset>
                <div class="my-3">
                  <form:label path="quantity" cssClass="form-label"><spring:message code="quantity"/></form:label>
                  <div class="input-group">
                    <span class="input-group-text"><i class="fa fa-layer-group"></i></span>
                    <c:if test="${request != null}">
                      <form:input path="quantity" min="1" max="${pool.minQuantity - pool.requestsCount + request.quantity}" type="number" cssClass="form-control" value="${request.quantity}" required="required"/>
                      <span class="input-group-text"><spring:message code="total"/>: $<span id="total">${request.quantity * pool.product.price}</span></span>
                    </c:if>
                    <c:if test="${request == null}">
                      <form:input path="quantity" min="1" max="${pool.minQuantity - pool.requestsCount}" type="number" cssClass="form-control" required="required"/>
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

  <a href="<c:if test="${param.nexturl != null}">
                  ${baseURL}<c:out value="${param.nexturl}"/>
                </c:if>
                <c:if test="${param.nexturl == null}">
                  ${baseURL}pools
                </c:if>" class="btn btn-link mb-1 text-decoration-none link-color fw-bold">
    <i class="fa fa-angle-left me-2"></i><spring:message code="back"/>
  </a>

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

            <c:if test="${auth_user != null && auth_user.company == null && pool.requestsCount < pool.minQuantity}">
              <div class="d-grid mt-4">
                <button type="button" class="btn btn-primary button-color" data-bs-toggle="modal" data-bs-target="#request-interaction">
                  <c:if test="${request != null}">
                    <i class="fa fa-edit me-2"></i><spring:message code="edit_your_request"/>
                  </c:if>
                  <c:if test="${request == null}">
                    <i class="fa fa-right-to-bracket me-2"></i><spring:message code="make_your_request"/>
                  </c:if>
                </button>

                <c:if test="${request != null}">
                  <button type="button" class="btn btn-danger mt-2" data-bs-toggle="modal" data-bs-target="#request-deletion">
                    <i class="fa fa-trash me-2"></i><spring:message code="delete_request"/>
                  </button>
                </c:if>
              </div>
            </c:if>
          </div>

          <div class="d-none d-md-flex align-items-center justify-content-center col-md-4">
            <c:if test="${pool.product.imageId != null}">
              <img src="${baseURL}images/${pool.product.imageId}" class="rounded" style="height: 200px; object-fit: cover" alt="Company Image">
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
  <c:if test="${auth_user != null && auth_user.company != null && auth_user.companyId == pool.product.companyId}">
    <c:if test="${pool.requestsCount < pool.minQuantity}">
      <h2 class="mt-4 logo-color"><spring:message code="requests"/></h2>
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
        <h2 class="mt-4 logo-color"><spring:message code="to_deliver" arguments="${notDeliveredRequests.size()}"/></h2>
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
                          <input type="hidden" name="nexturl" value="pools/${pool.id}"/>
                          <button type="submit" class="btn btn-success"><i class="fa fa-circle-check me-2"></i><spring:message code="deliver"/></button>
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
        <h2 class="logo-color"><spring:message code="delivered" arguments="${deliveredRequests.size()}"/></h2>
      </c:if>
      <c:if test="${empty notDeliveredRequests}">
        <h2 class="logo-color"><spring:message code="everything_delivered" arguments="${deliveredRequests.size()}"/></h2>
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
                        <spring:message code="name"/>: <c:out value="${request.user.firstName} ${request.user.lastName}"/>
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
</div>
</body>
</html>
