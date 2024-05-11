<%@page contentType="text/html;charset=UTF-8"%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<!DOCTYPE html>
<html>
<%@ include file="/templates/head.jsp" %>
<body>
<div class="container">
  <div class="row justify-content-center">
    <div class="col-lg-10 col-md-12">

      <a href="<c:if test="${param.nexturl != null}">
                  ${baseURL}<c:out value="${param.nexturl}"/>
                </c:if>
                <c:if test="${param.nexturl == null}">
                  ${baseURL}my_pools
                </c:if>" class="btn btn-link mb-1 text-decoration-none link-color fw-bold"><i
        class="fa fa-angle-left me-2"></i><spring:message
        code="back"/></a>

      <div class="card shadow">
        <div class="card-body">
          <legend class="border-bottom fw-bold mb-4"><spring:message code="pool.edit"/></legend>
          <form:form method="post" modelAttribute="pool_form">
            <fieldset>
              <div class="mb-3">
                <form:label path="minQuantity" class="form-label"><spring:message code="pool.minimun_quantity"/></form:label>
                <form:input path="minQuantity" type="number" class="form-control" value="${pool.minQuantity}" required="required"/>
                <form:errors path="minQuantity" cssClass="text-danger" element="p"/>
              </div>

              <c:if test="${param.nexturl != null}">
                <form:input path="nextURL" type="hidden" value="${param.nexturl}"/>
              </c:if>

              <div class="mt-2">
                <a href="<c:if test="${param.nexturl != null}">
                  ${baseURL}<c:out value="${param.nexturl}"/>
                </c:if>
                <c:if test="${param.nexturl == null}">
                  ${baseURL}pools
                </c:if>" class="btn btn-secondary"><spring:message code="cancel"/></a>
                <button class="btn btn-outline-success"><spring:message code="edit"/></button>
              </div>
            </fieldset>
          </form:form>
        </div>
      </div>
    </div>
  </div>
  <div class="row">
    <c:forEach var="request" items="${requests}">
      <c:set var="total" value="${pool.product.price * request.quantity}"/>
      <div class="col-lg-3">
        <div class="card shadow mb-3">
          <div class="card-body">
            <h6 class="card-title"><spring:message code="requestId"/>: ${request.id}</h6>
            <p class="card-text"><spring:message code="quantity"/>: ${request.quantity}</p>
            <p class="card-text"><spring:message code="email"/>: ${request.user.email}</p>
            <p class="card-text"><spring:message code="name"/>: ${request.user.firstName} ${request.user.lastName}</p>
            <p class="card-text"><spring:message code="total"/>: $${total}</p>
          </div>
        </div>
      </div>
    </c:forEach>
  </div>
</div>
</body>
</html>
