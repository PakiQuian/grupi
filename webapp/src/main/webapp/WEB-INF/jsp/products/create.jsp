<%@ page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html>
<%@ include file="/WEB-INF/jsp/templates/head.jsp" %>
<body>
<div class="container">
  <div class="row justify-content-center">
    <div class="col-lg-10 col-md-12">

      <a href="<c:if test="${param.nexturl != null}">
                  ${baseURL}<c:out value="${param.nexturl}"/>
                </c:if>
                <c:if test="${param.nexturl == null}">
                  ${baseURL}my_products
                </c:if>" class="btn btn-link mb-1 text-decoration-none link-color fw-bold">
        <i class="fa fa-angle-left me-2"></i><spring:message code="back"/>
      </a>

      <div class="card shadow">
        <div class="card-body">
          <legend class="border-bottom fw-bold mb-4"><spring:message code="product.create"/></legend>
          <form:form modelAttribute="product_form" method="post" enctype="multipart/form-data">
            <fieldset>
              <div class="row">
                <div class="col-md-6 mb-3">
                  <form:label path="name" cssClass="form-label"><spring:message code="name"/></form:label>
                  <div class="input-group">
                    <span class="input-group-text"><i class="fa fa-font"></i></span>
                    <form:input path="name" type="text" cssClass="form-control" required="required"/>
                  </div>
                  <form:errors path="name" cssClass="text-danger" element="p"/>
                </div>
                <div class="col-md-6 mb-3">
                  <form:label path="categoryId" cssClass="form-label"><spring:message code="category"/></form:label>
                  <div class="input-group">
                    <span class="input-group-text"><i class="fa fa-layer-group"></i></span>
                    <form:select path="categoryId" cssClass="form-select form-control" required="required">
                      <form:option value="-1" label="---------"/>
                      <c:forEach items="${categories}" var="category">
                        <form:option value="${category.id}">
                          <spring:message code="category.${category.name}"/>
                        </form:option>
                      </c:forEach>
                    </form:select>
                  </div>
                  <form:errors path="categoryId" cssClass="text-danger" element="p"/>
                </div>
              </div>

              <div class="mb-3">
                <form:label path="description" cssClass="form-label"><spring:message code="description"/></form:label>
                <div class="input-group">
                  <span class="input-group-text"><i class="fa fa-align-justify"></i></span>
                  <form:textarea path="description" type="text" cssClass="form-control" required="required"/>
                </div>
                <form:errors path="description" cssClass="text-danger" element="p"/>
              </div>

              <div class="mb-3">
                <form:label path="price" cssClass="form-label"><spring:message code="price"/></form:label>
                <div class="input-group">
                  <span class="input-group-text">$</span>
                  <form:input path="price" type="number" cssClass="form-control" required="required"/>
                </div>
                <form:errors path="price" cssClass="text-danger" element="p"/>
              </div>

              <div class="mb-3">
                <form:label path="document" cssClass="form-label"><spring:message code="image"/></form:label>
                <form:input path="document" type="file" cssClass="form-control" accept=".png,.jpg,.jpeg" required="required"/>
                <form:errors path="document" cssClass="text-danger" element="p"/>
              </div>

              <c:if test="${param.nexturl != null}">
                <form:input type="hidden" path="nextURL" value="${param.nexturl}"/>
              </c:if>

              <div class="mt-4 d-grid">
                <button class="btn btn-success">
                  <i class="fa fa-circle-plus me-2"></i><spring:message code="create"/>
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
