<%@ page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<!DOCTYPE html>
<html>
<c:set var="title" value="pools.edit"/>
<%@ include file="/WEB-INF/jsp/templates/head.jsp" %>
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
          <legend class="border-bottom fw-bold mb-4"><spring:message htmlEscape="true" code="pool.edit"/></legend>
          <form:form method="post" modelAttribute="pool_form">
            <fieldset>
              <div class="mb-3">
                <form:label path="minQuantity" class="form-label"><spring:message htmlEscape="true" code="pool.minimun_quantity"/></form:label>
                <div class="input-group">
                  <span class="input-group-text"><i class="fa fa-boxes-stacked"></i></span>
                  <form:input path="minQuantity" type="number" class="form-control" value="${pool.minQuantity}" required="required"/>
                </div>
                <form:errors path="minQuantity" cssClass="text-danger" element="p"/>
              </div>

              <c:if test="${param.nexturl != null}">
                <form:input path="nextURL" type="hidden" value="${param.nexturl}"/>
              </c:if>

              <div class="mt-2 d-grid">
                <button class="btn btn-success">
                  <i class="fa fa-floppy-disk me-2"></i><spring:message htmlEscape="true" code="save"/>
                </button>
              </div>
            </fieldset>
          </form:form>
        </div>
      </div>
    </div>
  </div>
</div>
</body>
</html>
