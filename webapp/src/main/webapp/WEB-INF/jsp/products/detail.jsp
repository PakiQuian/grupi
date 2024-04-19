<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<%@ include file="/templates/head.jsp" %>
<body>
<div class="modal fade" id="createPoolModal" tabindex="-1" aria-labelledby="createPoolModalLabel" aria-hidden="true">
    <div class="modal-dialog">
        <div class="modal-content">
            <form action="${baseURL}products/${product.id}/pools/create" method="post">
                <div class="modal-header">
                    <h1 class="modal-title fs-5" id="createPoolModalLabel"><spring:message code="pool.create"/></h1>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>
                <div class="modal-body">
                    <fieldset>
                        <div class="mb-3">
                            <label for="min_quantity" class="form-label"><spring:message code="pool.minimun_quantity"/>:</label>
                            <input type="number" class="form-control" id="min_quantity" name="min_quantity" required>
                        </div>
                    </fieldset>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal"><spring:message code="close"/></button>
                    <button class="btn btn-outline-success"><spring:message code="create"/></button>
                </div>
            </form>
        </div>
    </div>
</div>

<div class="container">
    <%@ include file="/templates/messages.jsp" %>

    <div class="row">
        <div class="col-md-8">
            <div class="card shadow">
                <div class="card-header d-flex justify-content-between align-items-center">
                    <div>
                        <i class="fa fa-circle-info me-2"></i><spring:message code="general_information"/>
                    </div>
                    <div>
                        <button type="button" class="btn btn-sm btn-success" data-bs-toggle="modal"
                                data-bs-target="#createPoolModal">
                            <i class="fa fa-plus me-2"></i><spring:message code="pool.create"/>
                        </button>
                    </div>
                </div>
                <div class="card-body">
                    <div class="table-responsive">
                        <table class="table table-striped table-borderless mb-0">
                            <tbody>
                            <tr>
                                <th scope="row" style="width: 50%"><spring:message code="name"/></th>
                                <td><c:out value="${product.name}"/></td>
                            </tr>
                            <tr>
                                <th scope="row"><spring:message code="description"/></th>
                                <td><c:out value="${product.description}"/></td>
                            </tr>
                            <tr>
                                <th scope="row"><spring:message code="price"/></th>
                                <td>$<c:out value="${product.price}"/></td>
                            </tr>
                            <tr>
                                <th scope="row"><spring:message code="company"/></th>
                                <td>
                                    <a href="${baseURL}companies/${product.company.id}" class="text-decoration-none">
                                        <c:out value="${product.company.name}"/>
                                    </a>
                                </td>
                            </tr>
                            <tr>
                                <th scope="row"><spring:message code="category"/></th>
                                <td>
                                    <c:out value="${product.categoryId}"/>
                                </td>
                            </tr>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>

            <div class="row mt-4">
                <c:forEach items="${pools}" var="pool">
                    <div class="col-lg-4 col-md-6">
                        <c:set value="${true}" var="inProductDetail"/>
                        <%@ include file="/templates/poolcard.jsp" %>
                    </div>
                </c:forEach>
            </div>
        </div>

        <div class="d-none d-md-block col-md-4">
            <img src="${baseURL}images/${product.imageId}" class="w-100 rounded shadow" alt="...">
        </div>
    </div>
</div>
</body>
</html>
