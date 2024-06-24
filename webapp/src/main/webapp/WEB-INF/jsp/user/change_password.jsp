<%@ page contentType="text/html;charset=UTF-8"%>

<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<!DOCTYPE html>
<html>
<c:set var="title" value="user.change_password"/>
<%@ include file="/WEB-INF/jsp/templates/head.jsp" %>
<body>
<div class="container">
  <%@ include file="/WEB-INF/jsp/templates/messages.jsp" %>

  <div class="row justify-content-center">
    <div class="col-lg-6 col-md-8">

      <a href="${baseURL}profile" class="btn btn-link mb-1 text-decoration-none link-color fw-bold">
        <i class="fa fa-angle-left me-2"></i><spring:message htmlEscape="true" code="back"/>
      </a>

      <div class="card shadow rounded-4">
        <div class="card-body">
          <form:form modelAttribute="change_password_form" method="post">
            <fieldset>
              <div class="row mb-3">
                <div class="col-6">
                  <form:label path="oldPassword" cssClass="form-label"><spring:message htmlEscape="true" code="old_password"/></form:label>
                  <div class="input-group">
                    <span class="input-group-text"><i class="fa fa-lock"></i></span>
                    <form:input path="oldPassword" type="password" cssClass="form-control" required="required"/>
                  </div>
                  <form:errors path="oldPassword" cssClass="text-danger" element="p"/>
                </div>
                <div class="col-6">
                  <form:label path="newPassword" cssClass="form-label"><spring:message htmlEscape="true" code="new_password"/></form:label>
                  <div class="input-group">
                    <span class="input-group-text"><i class="fa fa-lock"></i></span>
                    <form:input path="newPassword" type="password" cssClass="form-control" required="required"/>
                  </div>
                  <form:errors path="newPassword" cssClass="text-danger" element="p"/>
                </div>
              </div>

              <div class="mt-2 d-grid">
                <button class="btn btn-primary button-color"><spring:message htmlEscape="true" code="change_password"/></button>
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
