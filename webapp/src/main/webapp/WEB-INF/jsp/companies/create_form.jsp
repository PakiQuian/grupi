<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Create Company</title>
  <link href="/css/style.css" rel="stylesheet" />
  <!-- Bootstrap CSS -->
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0-alpha1/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="grey lighten-3">
<nav class="navbar navbar-expand-lg navbar-light bg-light">
  <div class="container-fluid">
    <a class="navbar-brand" href="#">Inicio</a>
  </div>
</nav>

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

<!-- Bootstrap Bundle with Popper -->
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0-alpha1/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
