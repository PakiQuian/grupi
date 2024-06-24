<%@ page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<c:set var="title" value="user.validate"/>
<%@ include file="/WEB-INF/jsp/templates/head.jsp" %>
<body>

<div class="container">
  <%@ include file="/WEB-INF/jsp/templates/messages.jsp" %>

  <div class="row justify-content-center">
    <div class="col-lg-6 col-md-8">
      <div class="card shadow">
        <div class="card-body text-center">
          <c:if test="${validated == true}">
            <h1 class="fw-bold mb-4 logo-color"><spring:message htmlEscape="true" code="account_validated"/></h1>
            <p class="mb-4"><spring:message htmlEscape="true" code="account_validated_message"/></p>
            <a href="${baseURL}pools" class="btn btn-primary button-color">
              <i class="fa fa-gavel me-2"></i><spring:message htmlEscape="true" code="go_to_pools"/>
            </a>
          </c:if>
          <c:if test="${validated == false}">
            <h1 class="fw-bold mb-4 text-danger"><spring:message htmlEscape="true" code="token_expired"/></h1>
            <p class="mb-4"><spring:message htmlEscape="true" code="token_expired_message"/></p>
            <a href="${baseURL}profile/resend_token" class="btn btn-primary button-color">
              <i class="fa fa-envelope me-2"></i><spring:message htmlEscape="true" code="resend_token_email"/>
            </a>
          </c:if>
        </div>
      </div>
    </div>
  </div>
</div>
</body>
</html>
