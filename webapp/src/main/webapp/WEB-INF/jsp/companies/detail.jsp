<%@page contentType="text/html;charset=UTF-8"%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>

<!DOCTYPE html>
<html>
    <%@ include file="/templates/head.jsp" %>
    <body>
        <div class="container">
            <%@ include file="/templates/messages.jsp" %>
            <div class="row">
            <div class="card shadow col-md-8">
                <div class="card-header"><i class="fa fa-circle-info me-2"></i><spring:message code="general_information"/></div>
                <div class="card-body">
                    <div class="table-responsive">
                        <table class="table table-striped table-borderless mb-0">
                            <tbody>
                                <tr>
                                    <th scope="row" style="width: 50%"><spring:message code="name"/></th>
                                    <td><c:out value="${company.name}"/></td>
                                </tr>
                                <tr>
                                    <th scope="row"><spring:message code="address"/></th>
                                    <td><c:out value="${company.address}"/></td>
                                </tr>
                                <tr>
                                    <th scope="row"><spring:message code="email"/></th>
                                    <td><c:out value="${company.email}"/></td>
                                </tr>
                                <tr>
                                    <th scope="row"><spring:message code="phone"/></th>
                                    <td><c:out value="${company.phone}"/></td>
                                </tr>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>

            <div class="d-none d-md-block col-md-4">
                <img src="${baseURL}images/${company.imageId}" class="w-100 rounded shadow" alt="...">
            </div>
            </div>
                <h1><spring:message code="pools"/></h1>
                <div class="col-lg-8">
                    <c:if test="${empty pools}">
                        <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;" alt="Empty list">
                    </c:if>
                    <div class="row" id="list">
                        <c:forEach items="${pools}" var="pool">
                            <div class="col-md-4 col-sm-6">
                                <%@ include file="/templates/pool_card.jsp" %>
                            </div>
                        </c:forEach>
                    </div>
                </div>

                <h1><spring:message code="products"/>:</h1>
                <div class="col-lg-8">
                    <c:if test="${empty products}">
                        <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;" alt="Empty list">
                    </c:if>
                    <div class="row" id="list">
                        <c:forEach items="${products}" var="product">
                            <div class="col-sm-6">
                                <%@ include file="/templates/product_card.jsp" %>
                            </div>
                        </c:forEach>
                    </div>
                </div>


        </div>
    </body>
</html>
