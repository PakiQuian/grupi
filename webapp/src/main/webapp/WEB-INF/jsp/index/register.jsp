<%@ page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<!DOCTYPE html>
<html>
<c:set var="title" value="index.register"/>
<%@ include file="/WEB-INF/jsp/templates/head.jsp" %>
<body>
<div class="container">
  <div class="row justify-content-center">
    <div class="col-lg-6 col-md-8">

      <a href="${baseURL}login" class="btn btn-link mb-1 text-decoration-none link-color fw-bold">
        <i class="fa fa-angle-left me-2"></i><spring:message htmlEscape="true" code="back"/>
      </a>

      <div class="card shadow rounded-4">
        <div class="card-body">
          <img src="${baseURL}media/logo.png" class="mx-auto d-block shake" style="width: 150px" alt="Logo">
          <legend class="fw-bold text-center mb-3 logo-color"><spring:message htmlEscape="true" code="grupi"/></legend>

          <div class="row justify-content-around mb-2">
            <div class="rounded-4 col-lg-5 register-option">
              <a href="${baseURL}register/user" class="text-decoration-none text-black">
                <div class="text-center">
                  <img src="${baseURL}media/user.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;" alt="User">
                  <span class="aesthetic-text"><spring:message htmlEscape="true" code="register.user"/></span>
                </div>
              </a>
            </div>

            <div class="d-lg-none my-4 mx-auto">
              <hr>
            </div>

            <div class="rounded-4 col-lg-5 register-option">
              <a href="${baseURL}register/company" class="text-decoration-none text-black">
                <div class="text-center">
                  <img src="${baseURL}media/business.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;" alt="Business">
                  <span class="aesthetic-text"><spring:message htmlEscape="true" code="register.company"/></span>
                </div>
              </a>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</div>
</body>
</html>
