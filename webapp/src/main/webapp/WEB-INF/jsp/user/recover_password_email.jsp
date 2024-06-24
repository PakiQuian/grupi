<%@ page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html>
<c:set var="title" value="user.recover_password_email"/>
<%@ include file="/WEB-INF/jsp/templates/head.jsp" %>
<body>
<div class="container">
  <%@ include file="/WEB-INF/jsp/templates/messages.jsp" %>

  <div class="row justify-content-center">
    <div class="col-lg-6 col-md-8">
      <div class="card shadow rounded-4">
        <div class="card-body">
          <form:form modelAttribute="recover_password_email_form" method="post">
            <fieldset>
              <div class="mb-3">
                <form:label path="email" cssClass="form-label"><spring:message htmlEscape="true" code="email"/></form:label>
                <div class="input-group">
                  <span class="input-group-text"><i class="fa fa-envelope"></i></span>
                  <form:input path="email" type="email" cssClass="form-control" required="required"/>
                </div>
                <form:errors path="email" cssClass="text-danger" element="p"/>
              </div>

              <div class="d-grid">
                <button class="btn btn-primary button-color">
                  <i class="fa fa-save me-2"></i><spring:message htmlEscape="true" code="send_password_recover_mail"/>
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
