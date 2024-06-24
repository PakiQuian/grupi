<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<!DOCTYPE html>
<html>
<c:set var="title" value="index.login"/>
<%@ include file="/WEB-INF/jsp/templates/head.jsp" %>
<body>
<div class="container">
  <%@ include file="/WEB-INF/jsp/templates/messages.jsp" %>

  <div class="row justify-content-center">
    <div class="col-lg-6 col-md-8">
      <div class="card shadow rounded-4">
        <div class="card-body">
          <img src="${baseURL}media/logo.png" class="mx-auto d-block shake" style="width: 150px" alt="Logo">
          <legend class="fw-bold text-center mb-3 logo-color"><spring:message htmlEscape="true" code="grupi"/></legend>

          <c:if test="${param.error != null}">
            <div class="alert alert-danger text-center"><spring:message htmlEscape="true" code="invalid_login"/></div>
          </c:if>

          <form method="post">
            <fieldset>
              <div class="mb-3">
                <label for="email" class="form-label"><spring:message htmlEscape="true" code="email"/></label>
                <div class="input-group">
                  <span class="input-group-text"><i class="fa fa-envelope"></i></span>
                  <input type="email" id="email" name="email" class="form-control" required>
                </div>
              </div>
              <div class="mb-3">
                <label for="password" class="form-label"><spring:message htmlEscape="true" code="password"/></label>
                <div class="input-group">
                  <span class="input-group-text"><i class="fa fa-lock"></i></span>
                  <input type="password" id="password" name="password" class="form-control" required>
                </div>
                <div class="text-end">
                  <small>
                    <a href="${baseURL}recover_password" class="link-color text-decoration-none"><spring:message htmlEscape="true" code="forgot_password"/></a>
                  </small>
                </div>
              </div>
              <div class="form-check mb-3">
                <input type="checkbox" name="rememberme" id="rememberme" class="form-check-input">
                <label for="rememberme" class="form-check-label"><spring:message htmlEscape="true" code="remember_me"/></label>
              </div>

              <div class="mt-2 d-grid">
                <button class="btn btn-primary button-color"><spring:message htmlEscape="true" code="login"/></button>
                <a class="btn btn-secondary mt-2" href="${baseURL}register"><spring:message htmlEscape="true" code="dont_have_account"/></a>
              </div>
            </fieldset>
          </form>
        </div>
      </div>
    </div>
  </div>
</div>
</body>
</html>
