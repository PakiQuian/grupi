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
                    <legend class="border-bottom fw-bold mb-4"><spring:message code="product.edit"/></legend>
                    <form method="post" enctype="multipart/form-data">
                        <fieldset>
                            <div class="row">
                                <div class="col-md-6 mb-3">
                                    <label for="name" class="form-label"><spring:message code="name"/></label>
                                    <input name="name" id="name" type="text" class="form-control" value="<c:out value="${product.name}"/>" required>
                                </div>
                            </div>
                            <div class="row">
                                <div class="col-md-6 mb-3">
                                    <label for="description" class="form-label"><spring:message code="description"/></label>
                                    <input name="description" id="description" type="text" class="form-control" value="<c:out value="${product.description}"/>" required>
                                </div>
                                <div class="col-md-6 mb-3">
                                    <label for="price" class="form-label"><spring:message code="price"/></label>
                                    <input name="price" id="price" type="number" class="form-control" value="<c:out value="${product.price}"/>" required>
                                </div>
                            </div>
                            <div class="row">
                                <div class="col-md-6 mb-3">
                                    <label for="category_id" class="form-label"><spring:message code="category"/></label>
                                    <select name="category_id" id="category_id" class="form-select form-control" required>
                                        <c:forEach items="${categories}" var="category">
                                            <option value="${category.id}" <c:if test="${product.categoryId == category.id}">selected</c:if>><c:out value="${category.name}"/></option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <div class="col-md-6 mb-3">
                                    <label for="image" class="form-label"><spring:message code="image"/></label>
                                    <input name="image" id="image" type="file" class="form-control">
                                </div>
                            </div>

                            <div class="row">
                                <div class="mt-2">
                                    <a href="${baseURL}products" class="btn btn-secondary"><spring:message code="cancel"/></a>
                                    <button class="btn btn-outline-success"><spring:message code="create"/></button>
                                </div>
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