<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html>
<%@ include file="/templates/head.jsp" %>
<body>
<div class="container">
    <%@ include file="/templates/messages.jsp" %>

    <div class="row">
        <div class="col-lg-4">
            <div class="card shadow mb-3">
                <div class="card-header"><i class="fa fa-bolt me-2"></i><spring:message code="actions"/></div>
                <div class="card-body">
                    <div class="d-grid">
                        <a class="btn btn-primary" href="${baseURL}pools/create"><spring:message
                                code="pool.create"/></a>
                    </div>
                </div>
            </div>

            <div class="card shadow mb-3">
                <div class="card-header"><i class="fa fa-filter me-2"></i><spring:message code="filters"/></div>
                <div class="card-body">
                    <form action="#list">
                        <legend class="text-muted border-bottom">
                            <spring:message code="filters.product"/>
                            <div class="mt-2">
                                <select name="product_id" id="product" class="form-control form-select">
                                    <option value="" <c:if test="${param.product_id != null}">selected</c:if>>
                                        ---------
                                    </option>
                                    <c:forEach items="${products}" var="product">
                                        <option value="${product.id}"
                                                <c:if test="${param.product_id == product.id}">selected</c:if>>${product.name}</option>
                                    </c:forEach>
                                </select>
                            </div>

                            <legend class="mt-2 text-muted border-bottom">
                                <spring:message code="filters.category"/>
                                <div class="mt-2">
                                    <select name="product_id" id="category" class="form-control form-select">
                                        <option value="" <c:if test="${param.product_id != null}">selected</c:if>>
                                            ---------
                                        </option>
                                        <c:forEach items="${products}" var="product">
                                            <option value="${product.id}"
                                                    <c:if test="${param.product_id == product.id}">selected</c:if>><c:out value="${product.name}" /></option>
                                        </c:forEach>
                                    </select>
                                </div>

                                <div class="d-grid">
                                    <button class="btn btn-secondary mt-3"><spring:message code="search"/></button>
                                    <c:if test="${param.product_id != null}">
                                        <a href="${requestScope['javax.servlet.forward.request_uri']}"
                                           class="btn btn-secondary mt-2"><spring:message code="search.clear"/></a>
                                    </c:if>
                                </div>
                    </form>
                </div>
            </div>
        </div>

        <div class="col-lg-8">
            <c:if test="${empty pools}">
                <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;"
                     alt="Empty list">
            </c:if>
            <div class="row" id="list">
                <c:forEach items="${pools}" var="pool">
                    <div class="col-md-4 col-sm-6">
                        <%@ include file="/templates/poolcard.jsp" %>
                    </div>
                </c:forEach>
            </div>
        </div>
    </div>
</div>
</body>
</html>
