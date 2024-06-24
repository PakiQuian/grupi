<%@ page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<!DOCTYPE html>
<html>
<c:set var="title" value="products.edit"/>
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
        <i class="fa fa-angle-left me-2"></i><spring:message htmlEscape="true" code="back"/>
      </a>

      <div class="card shadow">
        <div class="card-body">
          <legend class="border-bottom fw-bold mb-4"><spring:message htmlEscape="true" code="product.edit"/></legend>
          <form:form method="post" modelAttribute="product_form" enctype="multipart/form-data">
            <fieldset>
              <div class="row">
                <div class="col-md-6 mb-3">
                  <form:label path="name" cssClass="form-label"><spring:message htmlEscape="true" code="name"/></form:label>
                  <div class="input-group">
                    <span class="input-group-text"><i class="fa fa-font"></i></span>
                    <form:input path="name" type="text" cssClass="form-control" value="${product.name}" required="required"/>
                  </div>
                  <form:errors path="name" cssClass="text-danger" element="p"/>
                </div>

                <div class="col-md-6 mb-3">
                  <form:label path="categoryId" cssClass="form-label"><spring:message htmlEscape="true" code="category"/></form:label>
                  <div class="input-group">
                    <span class="input-group-text"><i class="fa fa-layer-group"></i></span>
                    <form:select path="categoryId" cssClass="form-select form-control" required="required">
                      <c:forEach items="${categories}" var="category">
                        <c:if test="${category.id == product.category.id}">
                          <form:option value="${category.id}" label="${category.name}" selected="selected"/>
                        </c:if>
                        <c:if test="${category.id != product.category.id}">
                          <form:option value="${category.id}">
                            <spring:message htmlEscape="true" code="category.${category.name}"/>
                          </form:option>
                        </c:if>
                      </c:forEach>
                    </form:select>
                  </div>
                  <form:errors path="categoryId" cssClass="text-danger" element="p"/>
                </div>
              </div>

              <div class="mb-3">
                <form:label path="description" cssClass="form-label"><spring:message htmlEscape="true" code="description"/></form:label>
                <div class="input-group">
                  <span class="input-group-text"><i class="fa fa-align-justify"></i></span>
                  <textarea name="description" id="description" class="form-control" required="required" aria-label="description">${product.description}</textarea>
                </div>
                <form:errors path="description" cssClass="text-danger" element="p"/>
              </div>

              <div class="mb-3">
                <form:label path="price" cssClass="form-label"><spring:message htmlEscape="true" code="price"/></form:label>
                <div class="input-group">
                  <span class="input-group-text">$</span>
                  <form:input path="price" type="number" min="0" cssClass="form-control" value="${product.price}" required="required"/>
                </div>
                <form:errors path="price" cssClass="text-danger" element="p"/>
              </div>

              <div class="mb-3">
                <form:label path="document" cssClass="form-label"><spring:message htmlEscape="true" code="image"/></form:label>
                <form:input path="document" type="file" cssClass="form-control" accept=".png,.jpg,.jpeg"/>
                <form:errors path="document" cssClass="text-danger" element="p"/>
              </div>

              <c:if test="${param.nexturl != null}">
                <form:input type="hidden" path="nextURL" value="${param.nexturl}"/>
              </c:if>

              <div class="mt-2 d-grid">
                <button class="btn btn-success">
                  <i class="fa fa-floppy-disk me-2"></i><spring:message htmlEscape="true" code="save"/>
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
