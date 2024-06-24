<%@ page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<!DOCTYPE html>
<html>
<c:set var="title" value="index.register_company"/>
<%@ include file="/WEB-INF/jsp/templates/head.jsp" %>
<body>
<div class="container">
  <div class="row justify-content-center">
    <div class="col-lg-6 col-md-8">

      <a href="${baseURL}register" class="btn btn-link mb-1 text-decoration-none link-color fw-bold">
        <i class="fa fa-angle-left me-2"></i><spring:message htmlEscape="true" code="back"/>
      </a>

      <div class="card shadow rounded-4">
        <div class="card-body">
          <img src="${baseURL}media/logo.png" class="mx-auto d-block shake" style="width: 150px" alt="Logo">
          <legend class="fw-bold text-center mb-3 logo-color"><spring:message htmlEscape="true" code="grupi"/></legend>
          <form:form modelAttribute="register_form" method="post" enctype="multipart/form-data">
            <fieldset>
              <div class="row mb-3">
                <div class="col-6">
                  <form:label path="firstName" cssClass="form-label"><spring:message htmlEscape="true" code="first_name"/></form:label>
                  <div class="input-group">
                    <span class="input-group-text"><i class="fa fa-font"></i></span>
                    <form:input path="firstName" type="text" cssClass="form-control" required="required"/>
                  </div>
                  <form:errors path="firstName" cssClass="text-danger" element="p"/>
                </div>
                <div class="col-6">
                  <form:label path="lastName" cssClass="form-label"><spring:message htmlEscape="true" code="last_name"/></form:label>
                  <div class="input-group">
                    <span class="input-group-text"><i class="fa fa-font"></i></span>
                    <form:input path="lastName" type="text" cssClass="form-control" required="required"/>
                  </div>
                  <form:errors path="lastName" cssClass="text-danger" element="p"/>
                </div>
              </div>
              <div class="mb-3">
                <form:label path="email" cssClass="form-label"><spring:message htmlEscape="true" code="email"/></form:label>
                <div class="input-group">
                  <span class="input-group-text"><i class="fa fa-envelope"></i></span>
                  <form:input path="email" type="email" cssClass="form-control" required="required"/>
                </div>
                <form:errors path="email" cssClass="text-danger" element="p"/>
              </div>

              <div class="row mb-3">
                <div class="col-6">
                  <form:label path="password" cssClass="form-label"><spring:message htmlEscape="true" code="password"/></form:label>
                  <div class="input-group">
                    <span class="input-group-text"><i class="fa fa-lock"></i></span>
                    <form:input path="password" type="password" cssClass="form-control" required="required"/>
                  </div>
                  <form:errors path="password" cssClass="text-danger" element="p"/>
                  <form:errors cssClass="text-danger mb-0" element="p"/>
                </div>
                <div class="col-6">
                  <form:label path="passwordConfirmation" cssClass="form-label"><spring:message htmlEscape="true" code="repeat_password"/></form:label>
                  <div class="input-group">
                    <span class="input-group-text"><i class="fa fa-lock"></i></span>
                    <form:input path="passwordConfirmation" type="password" cssClass="form-control"
                                required="required"/>
                  </div>
                  <form:errors path="passwordConfirmation" cssClass="text-danger" element="p"/>
                </div>
              </div>

              <div class="mb-3">
                <form:label path="locationId" cssClass="form-label"><spring:message
                  code="preferred_location"/></form:label>
                <div class="input-group">
                  <span class="input-group-text"><i class="fa fa-location-dot"></i></span>
                  <form:select path="locationId" cssClass="form-select form-control" required="required">
                    <form:option value="-1" label="---------"/>
                    <c:forEach items="${locations}" var="location">
                      <form:option value="${location.id}" label="${location.name}"/>
                    </c:forEach>
                  </form:select>
                </div>
                <form:errors path="locationId" cssClass="text-danger" element="p"/>
              </div>

              <div class="my-4 mx-auto">
                <hr>
              </div>

              <div class="row">
                <div class="col-md-6 mb-3">
                  <form:label path="companyName" cssClass="form-label"><spring:message
                    code="company_name"/></form:label>
                  <div class="input-group">
                    <span class="input-group-text"><i class="fa fa-font"></i></span>
                    <form:input path="companyName" type="text" cssClass="form-control" required="required"/>
                  </div>
                  <form:errors path="companyName" cssClass="text-danger" element="p"/>
                </div>
                <div class="col-md-6 mb-3">
                  <form:label path="companyAddress" cssClass="form-label"><spring:message
                    code="company_address"/></form:label>
                  <div class="input-group">
                    <span class="input-group-text"><i class="fa-solid fa-map-location-dot"></i></span>
                    <form:input path="companyAddress" type="text" cssClass="form-control" required="required"/>
                  </div>
                  <form:errors path="companyAddress" cssClass="text-danger" element="p"/>
                </div>
              </div>
              <div class="row">
                <div class="col-md-6 mb-3">
                  <form:label path="companyEmail" cssClass="form-label"><spring:message
                    code="company_email"/></form:label>
                  <div class="input-group">
                    <span class="input-group-text"><i class="fa fa-envelope"></i></span>
                    <form:input path="companyEmail" type="email" cssClass="form-control" required="required"/>
                  </div>
                  <form:errors path="companyEmail" cssClass="text-danger" element="p"/>
                </div>
                <div class="col-md-6 mb-3">
                  <form:label path="companyPhone" cssClass="form-label"><spring:message
                    code="company_phone"/></form:label>
                  <div class="input-group">
                    <span class="input-group-text"><i class="fa fa-phone"></i></span>
                    <form:input path="companyPhone" type="text" cssClass="form-control"
                                required="required"/>
                  </div>
                  <form:errors path="companyPhone" cssClass="text-danger" element="p"/>
                </div>
              </div>

              <div class="mb-3">
                <form:label path="cbu" cssClass="form-label"><spring:message htmlEscape="true" code="cbu"/></form:label>
                <div class="input-group">
                  <span class="input-group-text"><i class="fa fa-building-columns"></i></span>
                  <form:input path="cbu" type="text" cssClass="form-control" required="required"/>
                </div>
                <form:errors path="cbu" cssClass="text-danger" element="p"/>
              </div>

              <div class="mb-3">
                <form:label path="companyImage" cssClass="form-label"><spring:message htmlEscape="true" code="image"/></form:label>
                <form:input path="companyImage" type="file" cssClass="form-control" accept=".png,.jpg,.jpeg" required="required"/>
                <form:errors path="companyImage" cssClass="text-danger" element="p"/>
              </div>

              <div class="mt-2 d-grid">
                <button class="btn btn-primary button-color"><spring:message htmlEscape="true" code="register"/></button>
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
