<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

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
                    <form method="post" enctype="multipart/form-data">
                        <fieldset>
                            <div class="row">
                                <div class="col-md-6 mb-3">
                                    <label for="company_id" class="form-label"><spring:message code="company"/></label>
                                    <select name="company_id" id="company_id" class="form-control form-select"
                                            required>
                                        <option value="" selected>---------</option>
                                        <c:forEach items="${companies}" var="company">
                                            <option value="${company.id}"><c:out value="${company.name}"/></option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <div class="col-md-6 mb-3">
                                    <label for="name" class="form-label"><spring:message code="name"/></label>
                                    <input type="text" class="form-control" id="name" name="name" required>
                                </div>
                            </div>
                            <div class="row">
                                <div class="col-md-6 mb-3">
                                    <label for="description" class="form-label"><spring:message code="description"/></label>
                                    <input type="text" class="form-control" id="description" name="description"
                                           required>
                                </div>
                                <div class="col-md-6 mb-3">
                                    <label for="price" class="form-label"><spring:message code="price"/></label>
                                    <input type="number" class="form-control" id="price" name="price" required>
                                </div>
                                <div class="col-md-6 mb-3">
                                    <label for="category_id" class="form-label"><spring:message code="category"/></label>
                                    <select name="category_id" id="category_id" class="form-control form-select"
                                            required>
                                        <option value="" selected>---------</option>
                                        <c:forEach items="${categories}" var="category">
                                            <option value="${category.id}"><c:out value="${category.name}"/></option>
                                        </c:forEach>
                                    </select>
                                </div>
                            </div>

                            <div class="mb-3">
                                <label for="image" class="form-label"><spring:message code="image"/></label>
                                <input class="form-control" type="file" id="image" name="image" required>
                            </div>

                            <div class="mt-2">
                                <a href="${baseURL}products" class="btn btn-secondary"><spring:message code="cancel"/></a>
                                <button class="btn btn-outline-success"><spring:message code="create"/></button>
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