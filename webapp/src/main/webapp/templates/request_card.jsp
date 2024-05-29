<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix = "fmt" uri = "http://java.sun.com/jsp/jstl/fmt" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<div class="card shadow mb-4">
  <div class="card-header"><i class="fa fa-circle-info me-2"></i><spring:message code="request"/> <c:out
    value="${counter}"/>
  </div>
  <div class="card-body">
    <div class="row ms-2 d-flex justify-content-between align-items-center">
      <div class="col-5">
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
          <spring:message code="total"/>: <fmt:formatNumber value="${total}" type="currency"/>
        </div>
      </div>

      <!-- POOL STATUS: 0 WAITING, 1 DELIVERING, 2 PAUSED, 3 CANCELLED, 4 FINISHED -->
      <!-- REQUEST STATUS: 0 PENDING, 1 ACCEPTED, 2 REJECTED, 3 DELIVERED -->

      <c:if test="${requestStatus == 0}">
        <!-- Aceptar/Rechazar -->
        <div class="col d-flex flex-column align-items-center">
          <div class="row mb-2">
            <form action="${baseURL}requests/${request.id}/accept" method="post">
              <input type="hidden" name="nexturl" value="pools/${request.pool.id}"/>
              <button type="submit" class="btn btn-warning"><i
                class="fa fa-clipboard-check me-2"></i><spring:message code="accept"/></button>
            </form>
          </div>
          <div class="row">
            <form action="${baseURL}requests/${request.id}/reject" method="post">
              <input type="hidden" name="nexturl" value="pools/${request.pool.id}"/>
              <button type="submit" class="btn btn-danger"><i
                class="fa fa-ban me-2"></i><spring:message code="reject"/></button>
            </form>
          </div>
        </div>
      </c:if>
      <c:if test="${requestStatus == 1}">
        <c:if test="${poolStatus == 0}">
          <!-- Desaceptar -->
          <div class="col d-flex justify-content-end">
            <form action="${baseURL}requests/${request.id}/await" method="post">
              <input type="hidden" name="nexturl" value="pools/${request.pool.id}"/>
              <button type="submit" class="btn btn-danger"><i
                class="fa fa-xmark me-2"></i><spring:message code="unaccept"/></button>
            </form>
          </div>
        </c:if>
        <c:if test="${poolStatus == 1}">
          <!-- Entregar -->
          <div class="col d-flex justify-content-end">
            <form action="${baseURL}requests/${request.id}/deliver" method="post">
              <input type="hidden" name="nexturl" value="pools/${request.pool.id}"/>
              <button type="submit" class="btn btn-success"><i
                class="fa fa-circle-check me-2"></i><spring:message code="deliver"/></button>
            </form>
          </div>
        </c:if>
      </c:if>
      <c:if test="${requestStatus == 2}">
        <!-- Sin acción -->
        <div class="col d-flex justify-content-end"><i class="fa fa-xmark text-danger"></i></div>
      </c:if>
      <c:if test="${requestStatus == 3}">
        <c:if test="${poolStatus == 1}">
          <!-- Desentregar -->
          <div class="col d-flex justify-content-end">
            <form action="${baseURL}requests/${request.id}/accept" method="post">
              <input type="hidden" name="nexturl" value="pools/${request.pool.id}"/>
              <button type="submit" class="btn btn-danger"><i
                class="fa fa-xmark me-2"></i><spring:message code="undo_deliver"/></button>
            </form>
          </div>
        </c:if>
        <c:if test="${poolStatus == 4}">
          <!-- Sin acción -->
          <div class="col d-flex justify-content-end"><i class="fa fa-check text-success"></i></div>
        </c:if>
      </c:if>
    </div>
  </div>
</div>