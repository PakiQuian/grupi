<%@page contentType="text/html;charset=UTF-8"%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<%@ include file="/templates/head.jsp" %>
<body>
<div class="container">
  <%@ include file="/templates/messages.jsp" %>
  <c:set var="percentage" scope="session" value="${requestCount * 100 / pool.minQuantity}"/>

  <div class="row">
    <div class="col-md-8">

      <a href="<c:if test="${param.nexturl != null}">
                  ${baseURL}<c:out value="${param.nexturl}"/>
                </c:if>
                <c:if test="${param.nexturl == null}">
                  ${baseURL}my_requests
                </c:if>" class="btn btn-link mb-1 text-decoration-none link-color fw-bold"><i
        class="fa fa-angle-left me-2"></i><spring:message
        code="back"/></a>

      <div class="card shadow">
        <div class="card-header d-flex justify-content-between align-items-center">
          <div>
            <i class="fa fa-circle-info me-2"></i><spring:message code="general_information"/>
          </div>
          <div>
            <form id="cancelForm" action="${baseURL}requests/${request.id}/delete" method="post">
              <button type="button" onclick="cancelarPedido()" class="btn btn-sm btn-danger">
                Cancelar pedido
              </button>
            </form>
          </div>
        </div>
        <div class="card-body">
          <div class="table-responsive">
            <table class="table table-striped table-borderless mb-0">
              <tbody>
              <tr>
                <th scope="row" style="width: 50%"><spring:message code="product"/></th>
                <td><c:out value="${product.name}"/></td>
              </tr>
              <tr>
                <th scope="row"><spring:message code="quantity"/></th>
                <td>
                  <form method="post">
                    <div class="input-group">
                      <input type="number" id="quantity" name="quantity" class="form-control" value="<c:out value="${request.quantity}"/>" oninput="updateTotal()" min="1" max="${pool.minQuantity - requestCount + request.quantity}">
                      <button class="btn btn-primary">Guardar cambios</button>
                    </div>
                  </form>
                </td>
              </tr>
              <tr>
                <th scope="row"><spring:message code="price"/></th>
                <td>$<c:out value="${product.price}"/></td>
              </tr>
              <tr>
                <th scope="row"><spring:message code="total"/></th>
                <td>
                  $<span id="total">${product.price * request.quantity}</span>
                </td>
              </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
    <div class="col-md-4">
      <div class="card">
        <img src="${baseURL}images/${product.imageId}" class="card-img-top rounded-0" style="height: 100%; object-fit: cover" alt="...">
        <div class="progress">
          <div class="progress-bar
        <c:if test="${percentage < 15}">bg-danger</c:if>
        <c:if test="${percentage >= 15 && percentage < 50}">bg-warning</c:if>
        <c:if test="${percentage >= 50}">bg-success</c:if>"
               role="progressbar" style="width: ${percentage}%;"
               aria-valuenow="${percentage}" aria-valuemin="0" aria-valuemax="100">
          </div>
        </div>
        <p class="text-center text-muted" data-bs-toggle="modal" data-bs-target="#editPoolModal${pool.id}"><c:out value="${requestCount}"/>/<c:out value="${pool.minQuantity}"/></p>
      </div>
    </div>
  </div>
</div>

<script>
    function updateTotal() {
        var quantity = parseInt(document.getElementById('quantity').value);
        var price = parseFloat('${product.price}');
        var total = quantity * price;
        document.getElementById('total').innerText = total.toFixed(2);
    }

    function cancelarPedido() {
        var confirmacion = confirm("¿Está seguro de que desea cancelar el pedido?");
        if (confirmacion) {
            document.getElementById("cancelForm").submit();
        }
    }
</script>
</body>
</html>
