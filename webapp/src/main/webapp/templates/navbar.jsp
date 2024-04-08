<nav class="navbar navbar-expand-md navbar-dark bg-dark fixed-top shadow px-4">
    <a class="navbar-brand" href="${baseURL}"><i class="fa-solid fa-house me-2"></i>Inicio</a>
    <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav" aria-controls="navbarNav" aria-expanded="false" aria-label="Toggle navigation">
        <span class="navbar-toggler-icon"></span>
    </button>

    <div class="collapse navbar-collapse" id="navbarNav">
        <ul class="navbar-nav me-auto mb-2 mb-md-0">
            <li class="nav-item">
                <a class="nav-link" href="${baseURL}pools"><i class="fa-solid fa-gavel me-2"></i>Pools</a>
            </li>
            <li class="nav-item">
                <a class="nav-link" href="${baseURL}products"><i class="fa-solid fa-box-open me-2"></i>Products</a>
            </li>
            <li class="nav-item">
                <a class="nav-link" href="${baseURL}companies/create"><i class="fa-solid fa-building me-2"></i>I'm an enterprise</a>
            </li>
        </ul>
        <form action="${baseURL}products" class="d-flex" role="search">
            <input name="name" value="${param.name}" class="form-control me-2" type="search" placeholder="Product Name" aria-label="Search">
            <button class="btn btn-success" type="submit"><i class="fa-solid fa-magnifying-glass"></i></button>
        </form>
    </div>
</nav>