<nav class="navbar navbar-expand-lg navbar-light bg-light">
  <c:url value="/" var="homeURL" />
  <c:url value="/products" var="productsURL" />
  <c:url value="/company" var="companyURL" />

  <a class="navbar-brand" href="${homeURL}"><i class="material-icons">home</i> Inicio</a>
  <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarTogglerDemo02" aria-controls="navbarTogglerDemo02" aria-expanded="false" aria-label="Toggle navigation">
    <span class="navbar-toggler-icon"></span>
  </button>

  <div class="collapse navbar-collapse" id="navbarTogglerDemo02">
    <ul class="navbar-nav me-auto mb-2 mb-lg-0">
      <li class="nav-item">
        <a class="nav-link" href="${productsURL}">Productos</a>
      </li>
      <li class="nav-item">
        <a class="nav-link" href="${companyURL}">Sos una empresa?</a>
      </li>
    </ul>
    <form action="${productsURL}" method="get" class="mb-3">
      <div class="input-group">
        <input id="name" name="name" value="${param.name}" type="text" class="form-control" placeholder="Product name">
        <button class="btn btn-primary" type="submit">Search <i class="material-icons">search</i></button>
      </div>
    </form>
  </div>
</nav>
