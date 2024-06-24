<%@ page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<div class="card shadow-sm shadow-card">
  <div class="card-body" onclick="location.href='${baseURL}pools/${pool.id}'">
    <div class="row">
      <div class="<c:if test="${product_detail != 0}">col-md-8</c:if><c:if test="${product_detail == 0}">col-12</c:if>">
        <c:if test="${product_detail != 0}">
          <h4 class="card-title text-truncate">
            <span class="logo-color">
              <c:out value="${pool.product.name}"/>
            </span>
          </h4>

          <div class="text-muted text-truncate" title="<c:out value="${pool.product.company.name}"/>">
            <small>
              <i class="fa fa-building me-2"></i><c:out value="${pool.product.company.name}"/>
            </small>
          </div>
          <div class="text-muted text-truncate" title="<spring:message htmlEscape="true" code="category.${pool.product.category.name}"/>">
            <small>
              <i class="fa fa-icons me-2"></i><spring:message htmlEscape="true" code="category.${pool.product.category.name}"/>
            </small>
          </div>
          <div class="text-muted text-truncate">
            <small>
              <c:if test="${pool.location.id == null || pool.location.id == 1}">
                <i class="fa fa-location-dot me-2"></i><spring:message htmlEscape="true" code="pool.no_location"/>
              </c:if>
              <c:if test="${pool.location.id != null && pool.location.id != 1}">
                <span title="<c:out value="${pool.location.name}"/>">
                  <i class="fa fa-location-dot me-2"></i><c:out value="${pool.location.name}"/>
                </span>
              </c:if>
            </small>
          </div>
        </c:if>

        <c:if test="${product_detail == 0}">
          <h4 class="card-title text-truncate pb-1">
            <span class="logo-color">
              <spring:message htmlEscape="true" code="pool.location" arguments="${pool.location.name}"/>
            </span>
          </h4>
        </c:if>

        <h5 class="card-text pt-2"><fmt:formatNumber value="${pool.price}" type="currency"/></h5>

        <c:if test="${product_detail != 0}">
          <c:if test="${pool.product.rating == 0}">
            <div class="pb-2">
              <span class="text-muted"><spring:message htmlEscape="true" code="no_reviews"/></span>
            </div>
          </c:if>
          <c:if test="${pool.product.rating > 0}">
            <div class="pb-2" title="<fmt:formatNumber value="${pool.product.rating}" maxFractionDigits="2"/>">
              <fmt:formatNumber value="${pool.product.rating - (pool.product.rating % 1)}" type="number" var="rating"/>
              <c:forEach var="i" begin="1" end="${rating}" step="1">
                <i class="fas fa-star hovered-rating"></i>
              </c:forEach>
              <c:if test="${pool.product.rating % 1 >= 0.5}">
                <i class="far fa-star-half-alt hovered-rating"></i>
                <c:forEach var="i" begin="1" end="${5 - rating - 1}" step="1">
                  <i class="far fa-star hovered-rating"></i>
                </c:forEach>
              </c:if>
              <c:if test="${pool.product.rating % 1 < 0.5}">
                <c:forEach var="i" begin="1" end="${5 - rating}" step="1">
                  <i class="far fa-star hovered-rating"></i>
                </c:forEach>
              </c:if>
              (${pool.product.reviews.size()})
            </div>
          </c:if>
        </c:if>

        <c:if test="${my_request == 0}">
          <c:if test="${pool.status == pool_status[3]}">
            <p class="text-danger fw-bold mt-2" style="text-transform: uppercase"><spring:message htmlEscape="true" code="status.cancelled"/></p>
          </c:if>
          <c:if test="${pool.status == pool_status[1]}">
            <p class="text-warning fw-bold mt-2" style="text-transform: uppercase"><spring:message htmlEscape="true" code="status.delivering"/></p>
          </c:if>
          <c:if test="${pool.status == pool_status[4]}">
            <p class="text-secondary fw-bold mt-2" style="text-transform: uppercase"><spring:message htmlEscape="true" code="status.finished"/></p>
          </c:if>
          <c:if test="${pool.status == pool_status[2]}">
              <p class="text-info fw-bold mt-2" style="text-transform: uppercase"><spring:message htmlEscape="true" code="status.paused"/></p>
          </c:if>
          <c:if test="${pool.status == pool_status[0]}">
              <p class="text-success fw-bold mt-2" style="text-transform: uppercase"><spring:message htmlEscape="true" code="status.available"/></p>
          </c:if>
        </c:if>
      </div>

      <c:if test="${product_detail != 0}">
        <div class="col-md-4 d-flex align-items-center">
          <img src="${baseURL}images/${pool.product.documentId}" class="card-img-bottom rounded" style="height: 150px; object-fit: cover" alt="Product Image">
        </div>
      </c:if>
    </div>

    <c:if test="${my_request == 0}">
      <hr class="mt-0">
      <h5 class="card-text"><spring:message htmlEscape="true" code="products_requested" arguments="${request.quantity}"/></h5>
      <p class="card-text"><spring:message htmlEscape="true" code="total"/>: <fmt:formatNumber value="${pool.price * request.quantity}" type="currency"/></p>

      <c:if test="${request.status == request_status[0]}">
        <c:if test="${request.downPaymentDocumentId == null && pool.downPayment != 0}">
          <p class="text-secondary fw-bold" style="text-transform: uppercase"><spring:message htmlEscape="true" code="status.pending_down_payment"/></p>
        </c:if>
        <c:if test="${request.downPaymentDocumentId != null || pool.downPayment == 0}">
          <p class="text-secondary fw-bold" style="text-transform: uppercase"><spring:message htmlEscape="true" code="status.pending"/></p>
        </c:if>
      </c:if>

      <c:if test="${request.status == request_status[1]}">
        <c:if test="${pool.status == pool_status[0]}">
          <p class="text-info fw-bold" style="text-transform: uppercase"><spring:message htmlEscape="true" code="status.accepted"/></p>
        </c:if>
        <c:if test="${pool.status == pool_status[1]}">
          <c:if test="${request.finalPaymentDocumentId == null}">
            <p class="text-info fw-bold" style="text-transform: uppercase"><spring:message htmlEscape="true" code="status.pending_final_payment"/></p>
          </c:if>
          <c:if test="${request.finalPaymentDocumentId != null}">
            <p class="text-info fw-bold" style="text-transform: uppercase"><spring:message htmlEscape="true" code="status.not_delivered"/></p>
          </c:if>
        </c:if>
      </c:if>

      <c:if test="${request.status == request_status[3]}">
        <p class="text-success fw-bold" style="text-transform: uppercase"><spring:message htmlEscape="true" code="status.delivered"/></p>
      </c:if>

      <c:if test="${request.status == request_status[2]}">
        <p class="text-danger fw-bold" style="text-transform: uppercase"><spring:message htmlEscape="true" code="status.rejected"/></p>
      </c:if>
    </c:if>

    <c:set var="total" scope="session" value="${pool.pendingRequestsSum + pool.acceptedRequestsCount + pool.deliveredRequestsSum > pool.minQuantity ? pool.pendingRequestsSum + pool.acceptedRequestsCount + pool.deliveredRequestsSum : pool.minQuantity}"/>
    <c:set var="pendingPercentage" scope="session" value="${pool.pendingRequestsSum * 100 / total}"/>
    <c:set var="acceptedPercentage" scope="session" value="${(pool.acceptedRequestsSum + pool.deliveredRequestsSum) * 100 / total}"/>

    <div class="mt-2 mb-2">
      <div class="progress" title="<spring:message htmlEscape="true" code="pool_bar_description"/>">
        <div class="progress-bar
                  <c:if test="${acceptedPercentage < 15}">bg-danger</c:if>
                  <c:if test="${acceptedPercentage >= 15 && acceptedPercentage < 50}">bg-warning</c:if>
                  <c:if test="${acceptedPercentage >= 50}">bg-success</c:if>" role="progressbar" style="width: ${acceptedPercentage}%;">
        </div>
        <div class="progress-bar bg-requests" style="width: ${pendingPercentage}%;"></div>
      </div>
      <p class="text-center text-muted mb-0" title="<spring:message htmlEscape="true" code="pool_bar_description"/>" style="-webkit-user-select: none; -ms-user-select: none; user-select: none">
        <c:out value="${pool.acceptedRequestsSum + pool.deliveredRequestsSum}"/> / <c:out value="${pool.pendingRequestsSum + pool.acceptedRequestsSum + pool.deliveredRequestsSum}"/> / <c:out value="${pool.minQuantity}"/>
      </p>
    </div>

  </div>
</div>
