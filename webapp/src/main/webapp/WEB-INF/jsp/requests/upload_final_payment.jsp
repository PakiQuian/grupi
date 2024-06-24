<%@ page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html>
<c:set var="title" value="requests.upload_final_payment"/>
<%@ include file="/WEB-INF/jsp/templates/head.jsp" %>
<body>
<div class="container">
  <div class="row justify-content-center">
    <div class="col-lg-6 col-md-8">

      <a href="${baseURL}pools/${request.pool.id}" class="btn btn-link mb-1 text-decoration-none link-color fw-bold">
        <i class="fa fa-angle-left me-2"></i><spring:message htmlEscape="true" code="back"/>
      </a>

      <div class="card shadow rounded-4">
        <div class="card-body">
          <form:form modelAttribute="request_form" method="post" enctype="multipart/form-data">
            <fieldset>
              <div class="mb-3">
                <form:label path="receipt" cssClass="form-label"><spring:message htmlEscape="true" code="final_payment"/></form:label>
                <form:input path="receipt" type="file" cssClass="form-control" accept=".png,.jpg,.jpeg,.pdf" required="required"/>
                <form:errors path="receipt" cssClass="text-danger" element="p"/>
              </div>

              <div class="d-grid">
                <button class="btn btn-primary button-color">
                  <i class="fa fa-save me-2"></i><spring:message htmlEscape="true" code="upload_final_payment_receipt"/>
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
