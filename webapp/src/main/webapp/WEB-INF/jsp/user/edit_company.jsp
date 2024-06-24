<%@page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<!DOCTYPE html>
<html>
<c:set var="title" value="user.edit_company"/>
<%@ include file="/WEB-INF/jsp/templates/head.jsp" %>
<body>
<div class="container">
  <div class="row justify-content-center">
    <div class="col-lg-6 col-md-8">

      <a href="${baseURL}profile" class="btn btn-link mb-1 text-decoration-none link-color fw-bold">
        <i class="fa fa-angle-left me-2"></i><spring:message htmlEscape="true" code="back"/>
      </a>

      <div class="card shadow rounded-4">
        <div class="card-body">
          <form:form modelAttribute="edit_company_form" method="post">
            <fieldset>
              <div class="mb-3">
                <form:label path="companyAddress" cssClass="form-label"><spring:message
                  code="company_address"/></form:label>
                <div class="input-group">
                  <span class="input-group-text"><i class="fa-solid fa-map-location-dot"></i></span>
                  <form:input path="companyAddress" value="${current_user.company.address}" type="text" cssClass="form-control" required="required"/>
                </div>
                <form:errors path="companyAddress" cssClass="text-danger" element="p"/>
              </div>
              <div class="row">
                <div class="col-md-6 mb-3">
                  <form:label path="companyEmail" cssClass="form-label"><spring:message
                    code="company_email"/></form:label>
                  <div class="input-group">
                    <span class="input-group-text"><i class="fa fa-envelope"></i></span>
                    <form:input path="companyEmail" value="${current_user.company.email}" type="email" cssClass="form-control" required="required"/>
                  </div>
                  <form:errors path="companyEmail" cssClass="text-danger" element="p"/>
                </div>
                <div class="col-md-6 mb-3">
                  <form:label path="companyPhone" cssClass="form-label"><spring:message
                    code="company_phone"/></form:label>
                  <div class="input-group">
                    <span class="input-group-text"><i class="fa fa-phone"></i></span>
                    <form:input path="companyPhone" value="${current_user.company.phone}" type="text" cssClass="form-control" required="required"/>
                  </div>
                  <form:errors path="companyPhone" cssClass="text-danger" element="p"/>
                </div>
              </div>

              <div class="mb-3">
                <form:label path="cbu" cssClass="form-label"><spring:message htmlEscape="true" code="cbu"/></form:label>
                <div class="input-group">
                  <span class="input-group-text"><i class="fa fa-building-columns"></i></span>
                  <form:input path="cbu" value="${current_user.company.cbu}" type="text" cssClass="form-control" required="required"/>
                </div>
                <form:errors path="cbu" cssClass="text-danger" element="p"/>
              </div>

              <div class="mt-2 d-grid">
                <button class="btn btn-primary button-color"><spring:message htmlEscape="true" code="save"/></button>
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
