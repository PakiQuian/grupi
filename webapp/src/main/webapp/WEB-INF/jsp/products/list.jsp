<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<%@ include file="/templates/head.jsp" %>
<body>
<%@ include file="/templates/navbar.jsp" %>
<div class="container">
    <div class="row">
        <div class="col-md-3">
            <c:url value="/products" var="thisURL"/>
            <c:url value="/products/create" var="createURL"/>
        </div>
        <div class="col-md-3 offset-md-6">
            <a href="${createURL}" class="btn btn-primary">Create Product<i class="fa-solid fa-plus ms-2"></i></a>
        </div>
    </div>

    <div class="row">
        <c:forEach items="${products}" var="product">
            <c:url value="/products/${product.id}" var="productURL"/>
            <div class="col-md-3 mb-3">
                <div class="card shadow">
                    <div class="card-body">
                        <h5 class="card-title"><c:out value="${product.name}"/></h5>
                        <p class="card-text"><c:out value="${product.description}"/></p>
                        <p class="card-text">$<c:out value="${product.price}"/></p>
                        <p class="card-text"><c:out value="${product.company.name}"/></p>
                        <a href="${productURL}" class="btn btn-primary d-flex justify-content-center"><i class="fa-solid fa-ellipsis"></i></a>
                    </div>
                </div>
            </div>
        </c:forEach>
    </div>
</div>


</body>
</html>
