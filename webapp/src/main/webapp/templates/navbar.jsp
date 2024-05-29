<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<nav class="navbar navbar-expand-md navbar-dark bg-violet fixed-top shadow px-4">
  <a class="navbar-brand" href="${baseURL}">
    <img src="${baseURL}media/logo_bg.png" alt="logo" width="30" height="30" class="d-inline-block align-text-top">
    <span class="fw-bold align-middle"><spring:message code="grupi"/></span>
  </a>

  <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav" aria-controls="navbarNav" aria-expanded="false" aria-label="Toggle navigation">
    <span class="navbar-toggler-icon"></span>
  </button>

  <div class="collapse navbar-collapse" id="navbarNav">
    <ul class="navbar-nav me-auto">
      <li class="nav-item">
        <a class="nav-link" href="${baseURL}pools"><i class="fa fa-gavel me-2"></i><spring:message code="navbar.pools"/></a>
      </li>
      <li class="nav-item">
        <a class="nav-link" href="${baseURL}products"><i class="fa fa-box-open me-2"></i><spring:message code="navbar.products"/></a>
      </li>
    </ul>
    <ul class="navbar-nav">
      <c:if test="${auth_user != null && auth_user.company != null}">
        <li class="nav-item">
          <a class="nav-link" href="${baseURL}my_pools"><i class="fa fa-gavel me-2"></i><spring:message code="navbar.company_pools"/></a>
        </li>
        <li class="nav-item">
          <a class="nav-link" href="${baseURL}my_products"><i class="fa fa-box-open me-2"></i><spring:message code="navbar.company_products"/></a>
        </li>
      </c:if>
      <c:if test="${auth_user != null && auth_user.company == null}">
        <li class="nav-item">
          <a class="nav-link" href="${baseURL}my_requests"><i class="fa fa-hand-point-up me-2"></i><spring:message code="navbar.user_requests"/></a>
        </li>
      </c:if>

      <c:if test="${auth_user != null}">
        <li class="nav-item dropdown">
          <a class="nav-link dropdown-toggle" href="#" role="button" data-bs-toggle="dropdown" aria-expanded="false">
            <i class="fa fa-user me-2"></i><c:out value="${empty auth_user.firstName ? auth_user.email : auth_user.firstName}"/>
          </a>
          <ul class="dropdown-menu dropdown-menu-end">
            <li><a class="dropdown-item" href="${baseURL}profile"><i class="fa fa-cog me-2"></i><spring:message code="profile"/></a></li>
            <li><hr class="dropdown-divider"></li>
            <li><a class="dropdown-item" href="${baseURL}logout"><i class="fa fa-power-off me-2"></i><spring:message code="logout"/></a></li>
          </ul>
        </li>
      </c:if>
      <c:if test="${auth_user == null}">
        <li class="nav-item">
          <a class="nav-link" href="${baseURL}login"><i class="fa fa-sign-in-alt me-2"></i><spring:message code="login"/></a>
        </li>
      </c:if>
    </ul>
  </div>
</nav>

<script>
  document.addEventListener("DOMContentLoaded", function() {
    var currentURL = window.location.href;
    var navbarLinks = document.querySelectorAll(".navbar-nav a.nav-link");

    navbarLinks.forEach(function(link) {
      if (link.href === currentURL) {
        link.classList.add("active");
      }
    });
  });

</script>

<style>
  .navbar-nav a.nav-link {
    transition: background-color 0.3s, color 0.3s;
  }

  .navbar-nav a.nav-link:hover {
    background-color: #6ab8f5;
    color: #6c757d; /
  }

  .navbar-nav a.nav-link.active {
    background-color: #f8f9fa;
    color: #212529;
  }


</style>