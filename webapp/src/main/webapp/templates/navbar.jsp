<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>

<nav class="navbar navbar-expand-md navbar-dark bg-violet fixed-top shadow px-4">
    <a class="navbar-brand" href="${baseURL}"><i class="fa fa-house me-2"></i><spring:message code="navbar.home"/></a>
    <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav" aria-controls="navbarNav" aria-expanded="false" aria-label="Toggle navigation">
        <span class="navbar-toggler-icon"></span>
    </button>

    <div class="collapse navbar-collapse" id="navbarNav">
        <ul class="navbar-nav me-auto mb-2 mb-md-0">
            <li class="nav-item">
                <a class="nav-link" href="${baseURL}pools"><i class="fa fa-gavel me-2"></i><spring:message code="navbar.pools"/></a>
            </li>
            <li class="nav-item">
                <a class="nav-link" href="${baseURL}products"><i class="fa fa-box-open me-2"></i><spring:message code="navbar.products"/></a>
            </li>
            <li class="nav-item">
                <a class="nav-link" href="${baseURL}companies/create"><i class="fa fa-building me-2"></i><spring:message code="navbar.company"/></a>
            </li>
        </ul>
        <form action="${baseURL}products" class="d-flex" role="search">
            <input name="search" value="<c:out value="${param.search}"/>" class="form-control me-2 shadow-sm" type="search" placeholder="<spring:message code="navbar.search.placeholder"/>" aria-label="Search">
            <button class="btn btn-light shadow-sm" type="submit"><i class="fa fa-magnifying-glass"></i></button>
        </form>
    </div>
</nav>