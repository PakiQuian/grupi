<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>

<nav class="navbar navbar-expand-md navbar-dark bg-violet fixed-top shadow px-4">
  <a class="navbar-brand" href="${baseURL}"><i class="fa fa-house me-2"></i><spring:message code="navbar.home"/></a>

  <c:if test="${auth_user != null}">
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
        <c:if test="${auth_user.companyId == null}">
        <li class="nav-item">
          <a class="nav-link" href="${baseURL}companies/create"><i class="fa fa-building me-2"></i><spring:message code="navbar.company"/></a>
        </li>
        </c:if>
      </ul>
      <ul class="navbar-nav">
        <li class="nav-item dropdown">
          <a class="nav-link dropdown-toggle" href="#" role="button" data-bs-toggle="dropdown" aria-expanded="false">
            <i class="fa fa-user me-2"></i><c:out value="${auth_user.email}"/>
          </a>
          <ul class="dropdown-menu dropdown-menu-end">
            <li><a class="dropdown-item" href="${baseURL}profile"><i class="fa fa-cog me-2"></i><spring:message code="profile"/></a></li>
            <li><hr class="dropdown-divider"></li>
            <li><a class="dropdown-item" href="${baseURL}logout"><i class="fa fa-power-off me-2"></i><spring:message code="logout"/></a></li>
          </ul>
        </li>
      </ul>
    </c:if>
  </div>
</nav>