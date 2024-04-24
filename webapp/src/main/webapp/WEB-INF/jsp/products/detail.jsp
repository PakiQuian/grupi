<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<%@ include file="/templates/head.jsp" %>
<body>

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
                        <a href="${baseURL}pools/create" class="btn btn-sm btn-success">
                            <i class="fa fa-plus me-2"></i><spring:message code="pool.create"/>
                        </a>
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
                        <%@ include file="/templates/pool_card.jsp" %>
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
