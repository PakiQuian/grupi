<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<%@ include file="/templates/head.jsp" %>
<body>
<%@ include file="/templates/navbar.jsp" %>
<div class="container">
    <div class="card">
        <div class="card-body">
            <h5 class="card-title"><c:out value="${product.name}"/></h5>
            <p class="card-text"><c:out value="${product.description}"/></p>
            <p class="card-text">$<c:out value="${product.price}"/></p>
            <p class="card-text"><c:out value="${product.company.name}"/></p>
        </div>
    </div>
</div>
</body>
</html>
