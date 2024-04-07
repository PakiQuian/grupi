<nav class="navbar navbar-expand-lg navbar-dark bg-dark fixed-top shadow px-4">
    <c:url value="/" var="homeURL"/>
    <c:url value="/products" var="productsURL"/>
    <c:url value="/company" var="companyURL"/>
    <c:url value="/pools" var="poolURL"/>

    <a class="navbar-brand" href="${homeURL}"><i class="fa-solid fa-house me-2"></i>Inicio</a>
    <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarTogglerDemo02"
            aria-controls="navbarTogglerDemo02" aria-expanded="false" aria-label="Toggle navigation">
        <span class="navbar-toggler-icon"></span>
    </button>

    <div class="collapse navbar-collapse" id="navbarTogglerDemo02">
        <ul class="navbar-nav me-auto mb-2 mb-lg-0">
            <li class="nav-item">
                <a class="nav-link" href="${poolURL}"><i class="fa-solid fa-gavel me-2"></i>Pools</a>
            </li>
            <li class="nav-item">
                <a class="nav-link" href="${productsURL}"><i class="fa-solid fa-box-open me-2"></i>Products</a>
            </li>
            <li class="nav-item">
                <a class="nav-link" href="${companyURL}"><i class="fa-solid fa-building me-2"></i>I'm an enterprise</a>
            </li>
        </ul>
        <form action="${productsURL}" method="get" class="d-flex" role="search">
            <input id="name" name="name" value="${param.name}" class="form-control me-2" type="search"
                   placeholder="Product Name" aria-label="Search">
            <button class="btn btn-success" type="submit"><i class="fa-solid fa-magnifying-glass"></i></button>
        </form>
    </div>
</nav>
