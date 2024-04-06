<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<%@ include file="/templates/head.jsp" %>
<body>
<%@ include file="/templates/navbar.jsp" %>
<c:url value="/requests/create-by-email" var="createRequestUrl"/>
<div class="container">
    <div class="card">
        <div class="card-body">
            <h5 class="card-title"><c:out value="${product.name}"/></h5>
            <p class="card-text"><c:out value="${product.description}"/></p>
            <p class="card-text">$<c:out value="${product.price}"/></p>
            <p class="card-text"><c:out value="${product.company.name}"/></p>
        </div>
        <div>
            <div class="row">
            <c:forEach var="pool" items="${pools}">
            <div class="col-lg-4 col-md-4 col-sm-12">

                <div class="card product-card">
                <img src="https://http2.mlstatic.com/D_NQ_NP_654406-MLA52216239219_102022-O.webp"
                     class="card-img-top" alt="...">
                <div class="card-body">
                    <p class="card-text"><c:out value="Minimum amount for purchase: ${pool.minQuantity}"></c:out></p>
                    <div class="progress">
                        <div class="progress-bar" role="progressbar" style="width: ${requests[pool.id] * 100 / pool.minQuantity}%;"
                             aria-valuenow="${requests[pool.id] * 100 / pool.minQuantity}" aria-valuemin="0" aria-valuemax="100">
                                ${requests[pool.id] * 100 / pool.minQuantity}%
                        </div>
                    </div>
                    <p>Cantidad actual: <span id="currentAmount1"><c:out value="${requests[pool.id]}"></c:out></span></p>

                    <form action="${createRequestUrl}" method="post">
                        <div class="mb-3">
                            <label for="quantity" class="form-label">Enter quantity</label>
                            <input type="number" class="form-control" id="quantity" name="quantity" min="1" value="1">
                        </div>
                        <div class="mb-3">
                            <label for="customerEmail" class="form-label">Enter email</label>
                            <input type="customerEmail" class="form-control" id="customerEmail" name="customerEmail">
                        </div>
                        <input type="hidden" name="poolId" value="${pool.id}">
                        <button type="submit" class="btn btn-primary">Make Request!</button>
                    </form>
                </div>
                </div></div>
            </c:forEach></div>
        </div>
        </div>
    </div>

</div>
</body><!-- Bootstrap Bundle with Popper -->
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0-alpha1/dist/js/bootstrap.bundle.min.js"></script>

<script>
    // JavaScript para actualizar la barra de progreso y manejar el envío del formulario
</script>
</html>
