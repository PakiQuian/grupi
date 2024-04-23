<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>


<c:set var="percentage" scope="session" value="${requestsCounts[pool.id] * 100 / pool.minQuantity}"/>

<div class="modal fade" id="editPoolModal${pool.id}" tabindex="-1" aria-labelledby="editPoolModalLabel" aria-hidden="true">
    <div class="modal-dialog">
        <div class="modal-content">
            <form action="${baseURL}products/${pool.productId}/pools/${pool.id}/edit" method="post">
                <div class="modal-header">
                    <h1 class="modal-title fs-5" id="editPoolModalLabel${pool.id}">Crear pool</h1>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>
                <div class="modal-body">
                    <fieldset>
                        <div class="mb-3">
                            <label for="min_quantity" class="form-label">Cantidad minima</label>
                            <input type="number" class="form-control" id="min_quantity" name="min_quantity" required>
                        </div>
                    </fieldset>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cerrar</button>
                    <button class="btn btn-outline-success">Guardar</button>
                </div>
            </form>
        </div>
    </div>
</div>

<div class="card shadow mb-3">
    <c:if test="${not inProductDetail}">
        <div class="card-header">
            <a href="${baseURL}products/${pool.productId}" class="text-decoration-none">
                <i class="fa fa-box-open me-2"></i><c:out value="${pool.product.name}"/>
            </a>
        </div>
        <img src="${baseURL}images/${pool.product.imageId}" class="card-img-top rounded-0"
             style="height: 200px; object-fit: cover" alt="..."/>
    </c:if>
    <div class="card-body">
        <c:if test="${not inProductDetail}">
            <p class="card-text"><spring:message code="price"/>: $${pool.product.price}</p>
        </c:if>
        <div class="progress">
            <div class="progress-bar
                <c:if test="${percentage < 15}">bg-danger</c:if>
                <c:if test="${percentage < 50}">bg-warning</c:if>
                <c:if test="${percentage >= 50}">bg-success</c:if>" role="progressbar" style="width: ${percentage}%;"
                 aria-valuenow="${percentage}" aria-valuemin="0" aria-valuemax="100"></div>
        </div>
        <p class="text-center text-muted" data-bs-toggle="modal" data-bs-target="#editPoolModal${pool.id}"><c:out value="${requestsCounts[pool.id]}"/>/<c:out value="${pool.minQuantity}"/> &#x270E;</p>
        <form action="${baseURL}pools/${pool.id}/requests/create" method="post">
            <fieldset>
                <div class="mb-3">
                    <label for="quantity_${pool.id}" class="form-label"><spring:message code="quantity"/>:</label>
                    <input type="number" class="form-control" id="quantity_${pool.id}" name="quantity" min="1"
                           max="${pool.minQuantity - requestsCounts[pool.id]}" required/>
                </div>
                <div class="mb-4">
                    <label for="email_${pool.id}" class="form-label"><spring:message code="email"/>:</label>
                    <input type="email" class="form-control" id="email_${pool.id}" name="email" required/>
                </div>
                <div class="d-grid">
                    <button class="btn btn-primary"><i class="fa fa-right-to-bracket me-2"></i><spring:message
                            code="join"/></button>
                </div>
            </fieldset>
        </form>
    </div>
</div>
