<%@ page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html>
<c:set var="title" value="reports.create"/>
<%@ include file="/WEB-INF/jsp/templates/head.jsp" %>
<body>
<div class="container">
  <div class="row justify-content-center">
    <div class="col-lg-6 col-md-8">

      <a href="<c:if test="${param.nexturl != null}">
                  ${baseURL}<c:out value="${param.nexturl}"/>
                </c:if>
                <c:if test="${param.nexturl == null}">
                  ${baseURL}my_pools
                </c:if>" class="btn btn-link mb-1 text-decoration-none link-color fw-bold">
        <i class="fa fa-angle-left me-2"></i><spring:message htmlEscape="true" code="back"/>
      </a>

      <div class="card shadow rounded-4">
        <div class="card-body">
          <form:form modelAttribute="report_form" method="post" acceptCharset="UTF-8">
            <fieldset>
              <div>
                <form:label path="description" cssClass="form-label"><spring:message htmlEscape="true" code="description"/></form:label>
                <div class="input-group">
                  <span class="input-group-text"><i class="fa fa-align-justify"></i></span>
                  <textarea name="description" id="description" class="form-control" required="required" aria-label="description"></textarea>
                </div>
                <form:errors path="description" cssClass="text-danger" element="p"/>
              </div>

              <c:if test="${param.nexturl != null}">
                <form:input path="nextURL" type="hidden" value="${param.nexturl}"/>
              </c:if>

              <div class="mt-4 d-grid">
                <button class="btn btn-primary button-color">
                  <i class="fa fa-paper-plane me-2"></i><spring:message htmlEscape="true" code="send_report"/>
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
