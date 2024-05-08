<%@page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<!DOCTYPE html>
<html>
<%@ include file="/templates/head.jsp" %>
<body>
<div class="container">
  <div class="row justify-content-center">
    <div class="col-lg-4 col-md-6">
      <div class="card shadow rounded-4">
        <div class="card-body">
          <img src="${baseURL}media/logo.png" class="mx-auto d-block" style="width: 150px" alt="Logo">
          <legend class="fw-bold text-center mb-3">Group by sharing</legend>

          <form:form modelAttribute="register_form" method="post">
            <fieldset>
              <div class="mb-3">
                <form:label path="email" cssClass="form-label"><spring:message code="email"/></form:label>
                <form:input path="email" type="email" cssClass="form-control" required="required"/>
                <form:errors path="email" cssClass="text-danger" element="p"/>
              </div>
              <div class="mb-3">
                <form:label path="password" cssClass="form-label"><spring:message
                  code="password"/></form:label>
                <form:input path="password" type="password" cssClass="form-control" required="required"/>
                <form:errors path="password" cssClass="text-danger" element="p"/>
              </div>
              <div class="mb-3">
                <form:label path="passwordConfirmation" cssClass="form-label"><spring:message
                  code="repeat_password"/></form:label>
                <form:input path="passwordConfirmation" type="password" cssClass="form-control" required="required"/>
                <form:errors path="passwordConfirmation" cssClass="text-danger" element="p"/>
              </div>
              <div class="mb-3">
                <form:label path="firstName" cssClass="form-label"><spring:message
                  code="first_name"/></form:label>
                <form:input path="firstName" type="text" cssClass="form-control" required="required"/>
                <form:errors path="firstName" cssClass="text-danger" element="p"/>
              </div>
              <div class="mb-3">
                <form:label path="lastName" cssClass="form-label"><spring:message
                  code="last_name"/></form:label>
                <form:input path="lastName" type="text" cssClass="form-control" required="required"/>
                <form:errors path="lastName" cssClass="text-danger" element="p"/>
              </div>
              <div class="mb-3">
                <form:label path="locationId" cssClass="form-label"><spring:message
                  code="prefered_location"/></form:label>
                <form:select path="locationId" cssClass="form-select form-control" required="required">
                  <form:option value="-1" label="---------"/>
                  <c:forEach items="${locations}" var="location">
                    <form:option value="${location.id}" label="${location.name}"/>
                  </c:forEach>
                </form:select>
                <form:errors path="locationId" cssClass="text-danger" element="p"/>
              </div>
              <div class="mt-2 d-grid">
                <button class="btn btn-primary"><spring:message code="register"/></button>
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
