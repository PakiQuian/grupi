<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<c:set var="percentage" scope="session" value="${requestsCounts[pool.id] * 100 / pool.minQuantity}"/>

<div class="card shadow mb-3">
  <c:if test="${not inProductDetail}">
    <div class="card-header">
      <a href="${baseURL}products/${pool.productId}" class="text-decoration-none">
        <i class="fa fa-box-open me-2"></i><c:out value="${pool.product.name}"/>
      </a>
    </div>
    <img src="${baseURL}images/${pool.product.imageId}" class="card-img-top rounded-0" style="height: 200px; object-fit: cover" alt="..."/>
  </c:if>
  <div class="card-body">
    <c:if test="${not inProductDetail}">
      <p class="card-text"><spring:message code="price"/>: $${pool.product.price}</p>
    </c:if>
    <div class="progress">
      <div class="progress-bar
                <c:if test="${percentage < 15}">bg-danger</c:if>
                <c:if test="${percentage >= 15 && percentage < 50}">bg-warning</c:if>
                <c:if test="${percentage >= 50}">bg-success</c:if>" role="progressbar" style="width: ${percentage}%;"
           aria-valuenow="${percentage}" aria-valuemin="0" aria-valuemax="100"></div>
    </div>
    <p class="text-center text-muted" data-bs-toggle="modal" data-bs-target="#editPoolModal${pool.id}"><c:out value="${requestsCounts[pool.id]}"/>/<c:out value="${pool.minQuantity}"/></p>
    <form action="${baseURL}pools/${pool.id}/requests/create" method="post">
      <fieldset>

        <div class="mb-3">
          <c:if test="${auth_user.companyId == null}">
            <label for="quantity_${pool.id}" class="form-label"><spring:message code="quantity"/>:</label>
            <input type="number" class="form-control" id="quantity_${pool.id}" name="quantity" min="1" max="${pool.minQuantity - requestsCounts[pool.id]}" required oninput="updateTotal('${pool.id}', '${pool.product.price}')"/>
          </c:if>
        </div>
        <div class="mb-3" id="total_${pool.id}_container" style="display: none;">
          <label for="total_${pool.id}" class="form-label"><spring:message code="total"/>:</label>
          <p class="form-control-plaintext" id="total_${pool.id}" style="display: inline;">$0.00</p>
        </div>
        <div class="d-grid">
          <c:if test="${auth_user.companyId == null}">
            <button class="btn btn-sm btn-primary"><i class="fa fa-right-to-bracket me-2"></i><spring:message code="join"/></button>
          </c:if>
          <c:if test="${auth_user.companyId == pool.product.companyId}">
            <a class="btn btn-sm btn-success mt-2" href="${baseURL}pools/${pool.id}/edit"><i class="fa fa-edit me-2"></i><spring:message code="edit"/></a>
          </c:if>
        </div>
      </fieldset>
    </form>
  </div>
</div>

<script>
  function updateTotal(poolId, price) {
    var quantity = parseInt(document.getElementById('quantity_' + poolId).value);
    if (isNaN(quantity)) {
      document.getElementById('total_' + poolId + '_container').style.display = 'none';
      return;
    }
    var total = quantity * parseFloat(price);
    document.getElementById('total_' + poolId).innerText = '$' + total.toFixed(2);
    document.getElementById('total_' + poolId + '_container').style.display = 'block';
  }
</script>
