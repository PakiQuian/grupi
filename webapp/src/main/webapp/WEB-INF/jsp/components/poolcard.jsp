<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<c:set var="percentage" scope="session" value="${requestsCounts[pool.id] * 100 / pool.minQuantity}" />

<div class="card product-card h-100">
  <img src="${baseURL}images/${pool.product.imageId}" class="card-img-top mx-auto d-block" style="width: 50%;" alt="..." />
  <div class="card-body">
    <h5 class="card-title">Producto: ${pool.product.name}</h5>
    <p class="card-text">Precio: $${pool.product.price}</p>
    <div class="progress">
      <div class="progress-bar
                <c:if test="${percentage < 15}">bg-danger</c:if>
                <c:if test="${percentage < 50}">bg-warning</c:if>
                <c:if test="${percentage >= 50}">bg-success</c:if>" role="progressbar" style="width: ${percentage}%;" aria-valuenow="${percentage}" aria-valuemin="0" aria-valuemax="100"></div>
    </div>
    <p class="text-center text-muted">${requestsCounts[pool.id]}/${pool.minQuantity}</p>
    <form action="${baseURL}pools/${pool.id}/requests/create" method="post">
      <div class="mb-3">
        <label for="quantity_${pool.id}" class="form-label">Cantidad:</label>
        <input type="number" class="form-control" id="quantity_${pool.id}" name="quantity" min="1" max="${pool.minQuantity - requestsCounts[pool.id]}" required />
      </div>
      <div class="mb-3">
        <label for="email_${pool.id}" class="form-label">Mail:</label>
        <input type="email" class="form-control" id="email_${pool.id}" name="email" required />
      </div>
      <div class="d-grid mt-2">
        <button class="btn btn-primary">
          <i class="fa fa-right-to-bracket me-2"></i>Unirse
        </button>
      </div>
    </form>
  </div>
</div>
