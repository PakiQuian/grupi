<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <%@ include file="/templates/head.jsp" %>

</head>
<body>
<div class="container">
    <%@ include file="/templates/messages.jsp" %>

    <div class="row">
        <div class="col-md-8">
            <div class="card shadow">
                <div class="card-header">
                    <div class="d-flex justify-content-between align-items-center">
                        <div>
                            <i class="fa fa-info-circle me-2"></i>Pedido
                        </div>
                        <div>
                            <form id="cancelForm" action="<c:url value='/pools/requests/${request.id}/cancel' />" method="post">
                                <a href="#" onclick="cancelarPedido();" class="btn btn-sm btn-danger">
                                    Cancelar pedido
                                </a>
                            </form>
                        </div>
                    </div>
                </div>
                <div class="card-body">
                    <ul>
                        <li><strong>Producto:</strong> ${requestScope.name}</li>
                        <li><strong>Cantidad:</strong>
                            <form action="<c:url value='/pools/requests/${request.id}/update' />" method="post">
                                <input id="quantity" type="number" name="quantity" value="${request.quantity}" oninput="updateTotal()" min="1" max="${requestScope.maxQuantity}">
                                <button type="submit" class="btn btn-primary btn-sm">Guardar cambios</button>
                            </form>
                        </li>
                        <li><strong>Precio:</strong> ${requestScope.price}</li>
                        <li><strong>Total:</strong> <span id="total">${requestScope.price * request.quantity}</span></li>
                    </ul>
                </div>
                <div class="card-footer">
                    <!-- Buttons or additional content here -->
                </div>
            </div>
        </div>
        <div class="col-md-4">
            <div class="card">
                <img src="${baseURL}images/${requestScope.image}" class="card-img-top rounded-0" style="height: 100%; object-fit: cover" alt="...">
            </div>
        </div>
    </div>
</div>

</body>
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
</html>
