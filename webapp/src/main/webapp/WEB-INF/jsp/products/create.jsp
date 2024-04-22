<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<!DOCTYPE html>
<html>
<%@ include file="/templates/head.jsp" %>
<body>
<div class="container">
    <div class="row justify-content-center">
        <div class="col-lg-10 col-md-12">
            <div class="card shadow">
                <div class="card-body">
                    <legend class="border-bottom fw-bold mb-4"><spring:message code="product.create"/></legend>
                    <form:form modelAttribute="product_form" method="post" enctype="multipart/form-data">
                        <fieldset>
                            <div class="row">
                                <div class="col-md-6 mb-3">
                                    <form:label path="companyId" cssClass="form-label"><spring:message code="company"/></form:label>
                                    <form:select path="companyId" cssClass="form-select form-control"
                                                 required="required">
                                        <form:option value="-1" label="---------"/>
                                        <c:forEach items="${companies}" var="company">
                                            <form:option value="${company.id}"
                                                         label="${company.name}"/>
                                        </c:forEach>
                                    </form:select>
                                    <form:errors path="companyId" cssClass="text-danger" element="p"/>
                                </div>
                                <div class="col-md-6 mb-3">
                                    <form:label path="name" cssClass="form-label"><spring:message
                                            code="name"/></form:label>
                                    <form:input path="name" type="text" cssClass="form-control"
                                                required="required"/>
                                    <form:errors path="name" cssClass="text-danger" element="p"/>
                                </div>
                            </div>
                            <div class="row">
                                <div class="col-md-6 mb-3">
                                    <form:label path="description" cssClass="form-label"><spring:message
                                            code="description"/></form:label>
                                    <form:input path="description" type="text" cssClass="form-control"
                                                required="required"/>
                                    <form:errors path="description" cssClass="text-danger" element="p"/>
                                </div>
                                <div class="col-md-6 mb-3">
                                    <form:label path="price" cssClass="form-label"><spring:message
                                            code="price"/></form:label>
                                    <form:input path="price" type="number" cssClass="form-control"
                                                required="required"/>
                                    <form:errors path="price" cssClass="text-danger" element="p"/>
                                </div>
                            </div>
                            <div class="row">
                                <div class="col-md-6 mb-3">
                                    <form:label path="categoryId" cssClass="form-label"><spring:message
                                            code="category"/></form:label>
                                    <form:select path="categoryId" cssClass="form-select form-control"
                                                 required="required">
                                        <form:option value="-1" label="---------"/>
                                        <c:forEach items="${categories}" var="category">
                                            <form:option value="${category.id}"
                                                         label="${category.name}"/>
                                        </c:forEach>
                                    </form:select>
                                    <form:errors path="categoryId" cssClass="text-danger" element="p"/>
                                </div>
                            </div>
                            <div class="row">
                                <div class="col-md-6 mb-3">
                                    <form:label path="image" cssClass="form-label"><spring:message
                                            code="image"/></form:label>
                                    <form:input path="image" type="file" cssClass="form-control"
                                                required="required"/>
                                    <form:errors path="image" cssClass="text-danger" element="p"/>
                                </div>
                            </div>

                            <div class="row">
                                <div class="mt-2">
                                    <a href="${baseURL}products" class="btn btn-secondary"><spring:message
                                            code="cancel"/></a>
                                    <button class="btn btn-outline-success"><spring:message code="create"/></button>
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