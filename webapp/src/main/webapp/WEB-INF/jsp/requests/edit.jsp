<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<%@ include file="/templates/head.jsp" %>
<body>
<div class="container">
  <%@ include file="/templates/messages.jsp" %>

  <div class="row">
    <div class="col-md-8">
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
                <td><c:out value="${name}"/></td>
              </tr>
              <tr>
                <th scope="row"><spring:message code="quantity"/></th>
                <td>
                  <form method="post">
                    <div class="input-group">
                      <input type="number" id="quantity" name="quantity" class="form-control" value="<c:out value="${request.quantity}"/>" oninput="updateTotal()" min="1" max="${maxQuantity}">
                      <button class="btn btn-primary">Guardar cambios</button>
                    </div>
                  </form>
                </td>
              </tr>
              <tr>
                <th scope="row"><spring:message code="price"/></th>
                <td>$<c:out value="${price}"/></td>
              </tr>
              <tr>
                <th scope="row"><spring:message code="total"/></th>
                <td>
                  $<span id="total">${price * request.quantity}</span>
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
        <img src="${baseURL}images/${image}" class="card-img-top rounded-0" style="height: 100%; object-fit: cover" alt="...">
      </div>
    </div>
  </div>
</div>

<script>
    function updateTotal() {
        var quantity = parseInt(document.getElementById('quantity').value);
        var price = parseFloat('${price}');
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
