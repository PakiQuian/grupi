<%@page contentType="text/html;charset=UTF-8"%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<!DOCTYPE html>
<html>
<%@ include file="/templates/head.jsp" %>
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
          <legend class="border-bottom fw-bold mb-4"><spring:message code="product.edit"/></legend>
          <form:form method="post" modelAttribute="product_form" enctype="multipart/form-data">
            <fieldset>
              <div class="row">
                <div class="col-md-6 mb-3">
                  <form:label path="name" class="form-label"><spring:message code="name"/></form:label>
                  <form:input path="name" type="text" class="form-control" value="${product.name}" required="required"/>
                  <form:errors path="name" cssClass="text-danger" element="p"/>
                </div>
                <div class="col-md-6 mb-3">
                  <form:label path="description" class="form-label"><spring:message code="description"/></form:label>
                  <form:input path="description" type="text" class="form-control" value="${product.description}" required="required"/>
                  <form:errors path="description" cssClass="text-danger" element="p"/>
                </div>
              </div>
              <div class="row">
                <div class="col-md-6 mb-3">
                  <form:label path="price" class="form-label"><spring:message code="price"/></form:label>
                  <form:input path="price" type="number" class="form-control" value="${product.price}" required="required"/>
                  <form:errors path="price" cssClass="text-danger" element="p"/>
                </div>
                <div class="col-md-6 mb-3">
                  <form:label path="categoryId" class="form-label"><spring:message code="category"/></form:label>
                  <form:select path="categoryId" class="form-select form-control" required="required">
                    <c:forEach items="${categories}" var="category">
                      <c:choose>
                        <c:when test="${category.id eq product.category.id}">
                          <form:option value="${category.id}" selected="selected"><c:out value="${category.name}"/></form:option>
                        </c:when>
                        <c:otherwise>
                          <form:option value="${category.id}"><c:out value="${category.name}"/></form:option>
                        </c:otherwise>
                      </c:choose>
                    </c:forEach>
                  </form:select>
                  <form:errors path="categoryId" cssClass="text-danger" element="p"/>
                </div>
              </div>
              <div class="mb-3">
                <form:label path="image" class="form-label"><spring:message code="image"/></form:label>
                <form:input path="image" type="file" class="form-control" accept=".png,.jpg,.jpeg"/>
                <form:errors path="image" cssClass="text-danger" element="p"/>
              </div>

              <c:if test="${param.nexturl != null}">
                <form:input type="hidden" path="nextURL" value="${param.nexturl}"/>
              </c:if>

              <div class="row">
                <div class="mt-2">
                  <a href="<c:if test="${param.nexturl != null}">
                      ${baseURL}<c:out value="${param.nexturl}"/>
                    </c:if>
                    <c:if test="${param.nexturl == null}">
                      ${baseURL}products
                    </c:if>" class="btn btn-secondary"><spring:message code="cancel"/></a>
                  <button class="btn btn-outline-success"><spring:message code="save"/></button>
                </div>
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
