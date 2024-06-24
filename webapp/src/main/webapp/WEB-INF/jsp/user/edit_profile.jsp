<%@ page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<!DOCTYPE html>
<html>
<c:set var="title" value="user.edit_profile"/>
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
          <form:form modelAttribute="edit_profile_form" method="post">
            <fieldset>
              <div class="row mb-3">
                <div class="col-6">
                  <form:label path="firstName" cssClass="form-label"><spring:message htmlEscape="true" code="first_name"/></form:label>
                  <div class="input-group">
                    <span class="input-group-text"><i class="fa fa-font"></i></span>
                    <form:input path="firstName" type="text" cssClass="form-control" value="${current_user.firstName}" required="required"/>
                  </div>
                  <form:errors path="firstName" cssClass="text-danger" element="p"/>
                </div>
                <div class="col-6">
                  <form:label path="lastName" cssClass="form-label"><spring:message htmlEscape="true" code="last_name"/></form:label>
                  <div class="input-group">
                    <span class="input-group-text"><i class="fa fa-font"></i></span>
                    <form:input path="lastName" type="text" cssClass="form-control" value="${current_user.lastName}" required="required"/>
                  </div>
                  <form:errors path="lastName" cssClass="text-danger" element="p"/>
                </div>
              </div>

              <div class="mb-3">
                <form:label path="locationId" cssClass="form-label"><spring:message
                  code="preferred_location"/></form:label>
                <div class="input-group">
                  <span class="input-group-text"><i class="fa fa-location-dot"></i></span>
                  <form:select path="locationId" cssClass="form-select form-control" required="required">
                    <c:if test="${current_user.location.id == 1}">
                      <form:option value="-1" label="---------" selected="selected"/>
                    </c:if>
                    <c:forEach items="${locations}" var="location">
                      <c:if test="${location.id != 1}">
                        <c:if test="${location.id == current_user.location.id}">
                          <form:option value="${location.id}" label="${location.name}" selected="selected"/>
                        </c:if>
                        <c:if test="${location.id != current_user.location.id}">
                          <form:option value="${location.id}" label="${location.name}"/>
                        </c:if>
                      </c:if>
                    </c:forEach>
                  </form:select>
                </div>
                <form:errors path="locationId" cssClass="text-danger" element="p"/>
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
