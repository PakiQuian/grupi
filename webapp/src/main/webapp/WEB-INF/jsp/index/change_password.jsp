<%@page contentType="text/html;charset=UTF-8"%>

<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>

<!DOCTYPE html>
<html>
<%@ include file="/templates/head.jsp" %>
<body>
<div class="container">
  <%@ include file="/templates/messages.jsp" %>

  <div class="row justify-content-center">
    <div class="col-lg-10 col-md-12">

      <a href="<c:if test="${param.nexturl != null}">
                  ${baseURL}<c:out value="${param.nexturl}"/>
                </c:if>
                <c:if test="${param.nexturl == null}">
                  ${baseURL}profile
                </c:if>" class="btn btn-link mb-1 text-decoration-none link-color fw-bold"><i
        class="fa fa-angle-left me-2"></i><spring:message
        code="back"/></a>

      <div class="card shadow">
        <div class="card-body">
          <legend class="border-bottom fw-bold mb-4"><spring:message code="change_password"/></legend>
          <form method="post">
            <fieldset>
              <div class="row">
                <div class="col-md-6 mb-3">
                  <label for="old_password" class="form-label"><spring:message code="old_password"/></label>
                  <input name="old_password" id="old_password" type="password" class="form-control" required>
                </div>
                <div class="col-md-6 mb-3">
                  <label for="new_password" class="form-label"><spring:message code="new_password"/></label>
                  <input name="new_password" id="new_password" type="password" class="form-control" required>
                </div>
              </div>

              <div class="mt-2">
                <a href="${baseURL}profile" class="btn btn-secondary"><spring:message code="cancel"/></a>
                <button class="btn btn-outline-success"><spring:message code="change_password"/></button>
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
