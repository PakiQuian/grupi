<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<!DOCTYPE html>
<html>
<html lang="es">
<head>
    <%@ include file="/templates/head.jsp" %>
</head>
<body>
<%@ include file="/templates/navbar.jsp" %>
<c:url value="/companies/create" var="createUrl"/>
<div class="container mt-5">
    <form action="${createUrl}" method="post">
        <div class="mb-3">
            <label for="name" class="form-label">Nombre de la empresa:</label>
            <input type="text" class="form-control" id="name" name="name">
        </div>
        <div class="mb-3">
            <label for="contactName" class="form-label">Nombre de contacto:</label>
            <input type="text" class="form-control" id="contactName" name="contactName">
        </div>
        <div class="mb-3">
            <label for="email" class="form-label">Email de contacto:</label>
            <input type="email" class="form-control" id="email" name="email">
        </div>
        <div class="mb-3">
            <label for="phoneNumber" class="form-label">Numero de telefono:</label>
            <input type="tel" class="form-control" id="phoneNumber" name="phoneNumber">
        </div>
        <div class="mb-3">
            <label for="bestProduct" class="form-label">Mejor producto:</label>
            <input type="text" class="form-control" id="bestProduct" name="bestProduct">
        </div>
        <div class="mb-3">
            <label for="minPurchase" class="form-label">Cantidad minima de compra:</label>
            <input type="number" class="form-control" id="minPurchase" name="minPurchase">
        </div>
        <div class="mb-3">
            <label for="price" class="form-label">Precio:</label>
            <input type="number" step="0.01" class="form-control" id="price" name="price">
        </div>
        <div class="mb-3">
            <button type="submit" class="btn btn-primary">Crear Empresa</button>
        </div>
    </form>
</div>


</body>
</html>
