<%@page contentType="text/html;charset=UTF-8"%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<%@ include file="/templates/head.jsp" %>
<body>

<div class="container">

    <div class="row">
        <div class="col-md-8">
            <div class="card shadow">
                <div class="card-header d-flex justify-content-between align-items-center">
                    <div>
                        <i class="fa fa-circle-info me-2"></i><spring:message code="general_information"/>
                    </div>
                    <div>
                        <c:if test="${auth_user.companyId == pool.product.companyId}">
                            <a href="${baseURL}products/${pool.product.id}/edit" class="btn btn-sm btn-success">
                                <spring:message code="edit"/>
                            </a>
                        </c:if>
                    </div>
                </div>
                <div class="card-body">
                    <div class="table-responsive">
                        <table class="table table-striped table-borderless mb-0">
                            <tbody>
                            <tr>
                                <th scope="row" style="width: 50%"><spring:message code="name"/></th>
                                <td>
                                    <a href="${baseURL}products/${pool.productId}" class="text-decoration-none">
                                        <c:out value="${pool.product.name}"/>
                                    </a>
                                </td>
                            </tr>
                            <tr>
                                <th scope="row"><spring:message code="description"/></th>
                                <td><c:out value="${pool.product.description}"/></td>
                            </tr>
                            <tr>
                                <th scope="row"><spring:message code="price"/></th>
                                <td>$<c:out value="${pool.product.price}"/></td>
                            </tr>
                            <tr>
                                <th scope="row"><spring:message code="company"/></th>
                                <td>
                                    <a href="${baseURL}companies/${pool.product.company.id}" class="text-decoration-none">
                                        <c:out value="${pool.product.company.name}"/>
                                    </a>
                                </td>
                            </tr>
                            <tr>
                                <th scope="row"><spring:message code="category"/></th>
                                <td>
                                    <c:out value="${pool.product.category.name}"/>
                                </td>
                            </tr>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>

        <div class="d-none d-md-block col-md-4">
            <div >
                <img src="${baseURL}images/${pool.product.imageId}" class="w-100 rounded shadow" alt="...">
            </div>
            <c:if test="${auth_user.companyId == pool.product.companyId && pool==null}">
                <div class="d-grid">
                    <a class="btn btn-primary" href="${baseURL}pools/create?productId=${pool.product.id}">
                        <spring:message code="pool.create"/>
                    </a>
                </div>
            </c:if>
            <div>
                <c:set value="${true}" var="inProductDetail"/>
                    <%@ include file="/templates/pool_card.jsp" %>
            </div>
        </div>


    </div>
    <c:if test="${auth_user.companyId == pool.product.companyId && !pool.active}">
        <h1>To deliver</h1>
        <div class="row">
            <c:forEach var="request" items="${activeReq}">
                <c:set var="total" value="${pool.product.price * request.quantity}"/>
                <div class="col-lg-3">
                    <div class="card shadow mb-3">
                        <div class="card-body">
                            <h6 class="card-title"><spring:message code="requestId"/>: ${request.id}</h6>
                            <p class="card-text"><spring:message code="quantity"/>: ${request.quantity}</p>
                            <p class="card-text"><spring:message code="email"/>: ${request.user.email}</p>
                            <p class="card-text"><spring:message code="name"/>: ${request.user.firstName} ${request.user.lastName}</p>
                            <p class="card-text"><spring:message code="total"/>: $${total}</p>
                            <form action="${baseURL}requests/${request.id}/toggle" method="post">
                                <button type="submit" class="btn btn-success"><i class="fa fa-check"></i></button>
                            </form>
                        </div>
                    </div>
                </div>
            </c:forEach>
        </div>

        <h1>Already delivered</h1>
        <div class="row">
            <c:forEach var="request" items="${notActiveReq}">
                <c:set var="total" value="${pool.product.price * request.quantity}"/>
                <div class="col-lg-3">
                    <div class="card shadow mb-3">
                        <div class="card-body">
                            <h6 class="card-title"><spring:message code="requestId"/>: ${request.id}</h6>
                            <p class="card-text"><spring:message code="quantity"/>: ${request.quantity}</p>
                            <p class="card-text"><spring:message code="email"/>: ${request.user.email}</p>
                            <p class="card-text"><spring:message code="name"/>: ${request.user.firstName} ${request.user.lastName}</p>
                            <p class="card-text"><spring:message code="total"/>: $${total}</p>
                            <form action="${baseURL}requests/${request.id}/toggle" method="post">
                                <button type="submit" class="btn btn-danger"><i class="fa fa-times"></i></button>
                            </form>
                        </div>
                    </div>
                </div>
            </c:forEach>
        </div>
    </c:if>

</div>
</body>
</html>
