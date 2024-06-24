<%@ page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html>
<c:set var="title" value="requests.edit"/>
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
          <form:form modelAttribute="request_form" method="post">
            <fieldset>
              <div class="mb-3">
                <form:label path="quantity" cssClass="form-label"><spring:message htmlEscape="true" code="quantity"/></form:label>
                <div class="input-group">
                  <span class="input-group-text"><i class="fa fa-layer-group"></i></span>
                  <form:input path="quantity" min="1" type="number" cssClass="form-control" value="${request.quantity}" required="required"/>
                  <div class="input-group-text">
                    <spring:message htmlEscape="true" code="total"/>: $<span id="total"><fmt:formatNumber minFractionDigits="0" value="${request.pool.price}"/></span>
                  </div>
                </div>
                <form:errors path="quantity" cssClass="text-danger" element="p"/>
              </div>

              <div class="d-grid">
                <button class="btn btn-primary button-color">
                  <i class="fa fa-save me-2"></i><spring:message htmlEscape="true" code="save"/>
                </button>
              </div>
            </fieldset>
          </form:form>

          <script>
              const quantityInput = document.querySelector('input[name="quantity"]');
              const total = document.querySelector('#total');

              quantityInput.addEventListener('input', () => {
                  const quantity = quantityInput.value;
                  if (quantity === '') {
                      total.textContent = '0';
                      return;
                  }
                  total.textContent = `\${(quantity * ${request.pool.price}).toLocaleString()}`;
              });
          </script>
        </div>
      </div>
    </div>
  </div>
</div>
</body>
</html>
