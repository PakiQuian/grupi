<%@ page contentType="text/html;charset=UTF-8" %>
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

          <c:if test="${param.error != null}">
            <div class="alert alert-danger text-center"><spring:message code="invalid_login"/></div>
          </c:if>
          <c:if test="${not empty messages}">
            <c:forEach var="message" items="${messages}">
              <div class="alert alert-success text-center">${message.message}</div>
            </c:forEach>
          </c:if>

          <form method="post">
            <fieldset>
              <div class="mb-3">
                <label for="email" class="form-label"><spring:message code="email"/></label>
                <input type="email" id="email" name="email" class="form-control" required>
              </div>
              <div class="mb-3">
                <label for="password" class="form-label"><spring:message code="password"/></label>
                <input type="password" id="password" name="password" class="form-control" required>
              </div>
              <div class="form-check mb-3">
                <input type="checkbox" name="rememberme" id="rememberme" class="form-check-input">
                <label for="rememberme" class="form-check-label"><spring:message code="remember_me"/></label>
              </div>

              <div class="mt-2 d-grid">
                <button class="btn btn-primary"><spring:message code="login"/></button>
                <a class="btn btn-secondary mt-2" href="${baseURL}register"><spring:message code="dont_have_account"/></a>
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
