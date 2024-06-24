<%@ page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<!DOCTYPE html>
<html>
<c:set var="title" value="pools.create"/>
<%@ include file="/WEB-INF/jsp/templates/head.jsp" %>
<body>
<div class="container">

  <div class="row justify-content-center">
    <div class="col-lg-10 col-md-12">

      <a href="${baseURL}my_pools" class="btn btn-link mb-1 text-decoration-none link-color fw-bold">
        <i class="fa fa-angle-left me-2"></i><spring:message htmlEscape="true" code="back"/>
      </a>

      <div class="card shadow">
        <div class="card-body">
          <legend class="border-bottom fw-bold mb-4"><spring:message htmlEscape="true" code="pool.create"/></legend>
          <form:form modelAttribute="pool_form" method="post">
            <fieldset>
              <div class="row">
                <div class="col-md-6 mb-3">
                  <form:label path="productId" cssClass="form-label"><spring:message htmlEscape="true" code="product"/></form:label>
                  <div class="input-group">
                    <span class="input-group-text"><i class="fa fa-box"></i></span>
                    <form:select path="productId" cssClass="form-select form-control" required="required">
                      <form:option value="-1" label="---------"/>
                      <c:forEach items="${products}" var="product">
                        <c:choose>
                          <c:when test="${product.id eq param.product_id}">
                            <form:option value="${product.id}" label="${product.name}" selected="selected"/>
                          </c:when>
                          <c:otherwise>
                            <form:option value="${product.id}" label="${product.name}"/>
                          </c:otherwise>
                        </c:choose>
                      </c:forEach>
                    </form:select>
                  </div>
                  <form:errors path="productId" cssClass="text-danger" element="p"/>
                </div>
                <div class="col-md-6 mb-3">
                  <form:label path="locationId" cssClass="form-label"><spring:message htmlEscape="true" code="location"/></form:label>
                  <div class="input-group">
                    <span class="input-group-text"><i class="fa fa-location-dot"></i></span>
                    <form:select path="locationId" cssClass="form-select form-control" required="required">
                      <form:option value="-1" label="---------"/>
                      <c:forEach items="${locations}" var="location">
                        <form:option value="${location.id}" label="${location.name}"/>
                      </c:forEach>
                    </form:select>
                  </div>
                  <form:errors path="locationId" cssClass="text-danger" element="p"/>
                </div>
              </div>

              <div class="row mb-3">
                <div class="col-md-6 mb-3">
                  <form:label path="minQuantity" cssClass="form-label"><spring:message htmlEscape="true" code="pool.minimun_quantity"/></form:label>
                  <div class="input-group">
                    <span class="input-group-text"><i class="fa fa-boxes-stacked"></i></span>
                    <form:input path="minQuantity" type="number" cssClass="form-control" required="required"/>
                  </div>
                  <form:errors path="minQuantity" cssClass="text-danger" element="p"/>
                </div>

                <div class="col-md-6 mb-3">
                  <form:label path="downPayment" cssClass="form-label"><spring:message htmlEscape="true" code="pool.down_payment"/></form:label>
                  <div class="input-group">
                    <span class="input-group-text"><i class="fa fa-money-check-dollar"></i></span>
                    <form:input path="downPayment" type="number" min="0" max="100" cssClass="form-control" required="required"/>
                    <span class="input-group-text">%</span>
                  </div>
                  <form:errors path="downPayment" cssClass="text-danger" element="p"/>
                </div>
              </div>

              <div class="mt-4 d-grid">
                <button class="btn btn-success">
                  <i class="fa fa-circle-plus me-2"></i><spring:message htmlEscape="true" code="create"/>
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
