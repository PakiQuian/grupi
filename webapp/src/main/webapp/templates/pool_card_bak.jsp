<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<c:set var="percentage" scope="session" value="${pool.requestsCount * 100 / pool.minQuantity}"/>

<div class="card shadow mb-3">
  <c:if test="${not inProductDetail}">
    <div class="card-header">
      <a href="${baseURL}pools/${pool.id}" class="link-color text-decoration-none">
        <i class="fa fa-box-open me-2"></i><c:out value="${pool.product.name}"/>
      </a>
      <c:if test="${inProfile}">
        <form id="cancelForm_${pool.id}" action="${baseURL}requests/${request.id}/delete" method="post">
          <button type="button" onclick="cancelarPedido('${pool.id}')" class="btn btn-sm btn-danger">
            Cancelar pedido
          </button>
        </form>
      </c:if>
      <c:if test="${auth_user.companyId == pool.product.companyId}">
        <form action="${baseURL}pools/${pool.id}/cancel" method="post">
          <button class="btn btn-sm btn-danger" type="submit">Cancel Pool</button>
        </form>
      </c:if>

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
    <p class="text-center text-muted"><c:out value="${pool.requestsCount}"/>/<c:out value="${pool.minQuantity}"/></p>
    <!-- TODO: revisar esta cosa. Pasar a una vista de solicitud de request con todos los detalles si ya hay request y resto de cosas -->


    <c:if test="${auth_user.companyId == pool.product.companyId}">
      <c:if test="${pool.finished}">
        <form action="${baseURL}pools/${pool.id}/finish" method="post">
          <button class="btn btn-sm btn-primary" type="submit">Finish Pool</button>
        </form>
      </c:if>
      <c:if test="${!pool.finished}">
        <form action="${baseURL}/pools/${pool.id}/copy" method="post">
          <button class="btn btn-sm btn-primary" type="submit">Restart Pool</button>
        </form>
      </c:if>
    </c:if>

    <c:choose>
    <c:when test="${inProfile}">
    <form action="${baseURL}requests/${request.id}/edit" method="post">
      </c:when>
      <c:otherwise>
      <!-- TODO: Hacer form posta -->
        <form action="${baseURL}pools/${pool.id}/requests/create" method="post">
      </c:otherwise>
    </c:choose>

        <fieldset>
          <c:if test="${auth_user.companyId == null}">
            <c:if test="${inProfile}">
              <div class="mb-3">
                <label for="quantity_${pool.id}" class="form-label"><spring:message code="quantity"/>:</label>
                <input type="number" class="form-control" id="quantity_${pool.id}" name="quantity" value="${request.quantity}" min="1" max="${pool.minQuantity - pool.requestsCount}" required oninput="updateTotal('${pool.id}', '${pool.product.price}')"/>
              </div>
            </c:if>
            <c:if test="${not inProfile}">
              <div class="mb-3">
                <label for="quantity_${pool.id}" class="form-label"><spring:message code="quantity"/>:</label>
                <input type="number" class="form-control" id="quantity_${pool.id}" name="quantity" min="1" max="${pool.minQuantity - pool.requestsCount}" required oninput="updateTotal('${pool.id}', '${pool.product.price}')"/>
              </div>
            </c:if>
          </c:if>

          <div class="mb-3" id="total_${pool.id}_container" style="display: none;">
            <label for="total_${pool.id}" class="form-label"><spring:message code="total"/>:</label>
            <p class="form-control-plaintext" id="total_${pool.id}" style="display: inline;">$0.00</p>
          </div>
          <div class="d-grid">
            <c:if test="${inProfile}">
              <button class="btn btn-sm btn-primary" type="submit" onclick="updateTotal('${pool.id}', '${pool.product.price}')"><i class="fa fa-save me-2"></i><spring:message code="save"/></button>
            </c:if>
            <c:if test="${not inProfile}">
              <c:choose>
                <c:when test="${auth_user.companyId == null}">
                  <button class="btn btn-sm btn-primary" onclick="updateTotal('${pool.id}', '${pool.product.price}')"><i class="fa fa-right-to-bracket me-2"></i><spring:message code="join"/></button>
                </c:when>
                <c:when test="${auth_user.companyId == pool.product.companyId}">
                  <a class="btn btn-sm btn-success mt-2" href="${baseURL}pools/${pool.id}/edit<c:if test="${pool_nexturl != null}">?nexturl=${pool_nexturl}</c:if>"><i class="fa fa-edit me-2"></i><spring:message code="edit"/></a>
                </c:when>
              </c:choose>
            </c:if>
          </div>

          <input type="hidden" name="nextURL" value="${pool_nexturl}"/>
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

  function cancelarPedido(poolId) {
    var confirmacion = confirm("¿Está seguro de que desea cancelar el pedido?");
    if (confirmacion) {
      document.getElementById("cancelForm_" + poolId).submit();
    }
  }
</script>
