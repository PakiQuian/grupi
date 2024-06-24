<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<nav class="navbar navbar-expand-md navbar-dark bg-violet fixed-top shadow px-4">
  <a class="navbar-brand" href="${baseURL}">
    <div class="d-flex">
      <img src="${baseURL}media/logo_bg.png" alt="logo" width="30" height="30">
      <span class="fw-bold align-middle ms-2"><spring:message htmlEscape="true" code="grupi"/></span>
    </div>
  </a>

  <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav" aria-controls="navbarNav" aria-expanded="false" aria-label="Toggle navigation">
    <span class="navbar-toggler-icon"></span>
  </button>

  <div class="collapse navbar-collapse" id="navbarNav">
    <ul class="navbar-nav me-auto">
      <li class="nav-item mx-2">
        <a class="nav-link" href="${baseURL}pools"><i class="fa fa-gavel me-2"></i><spring:message htmlEscape="true" code="navbar.pools"/></a>
      </li>
      <li class="nav-item mx-2">
        <a class="nav-link" href="${baseURL}products"><i class="fa fa-box-open me-2"></i><spring:message htmlEscape="true" code="navbar.products"/></a>
      </li>
    </ul>
    <ul class="navbar-nav">
      <%-- COMPANY --%>
      <c:if test="${current_user != null && current_user.validated && current_user.company != null && current_user.company.validated}">
        <li class="nav-item mx-2">
          <a class="nav-link" href="${baseURL}my_pools"><i class="fa fa-gavel me-2"></i><spring:message htmlEscape="true" code="navbar.company_pools"/></a>
        </li>
        <li class="nav-item mx-2">
          <a class="nav-link" href="${baseURL}my_products"><i class="fa fa-box-open me-2"></i><spring:message htmlEscape="true" code="navbar.company_products"/></a>
        </li>
      </c:if>

      <%-- CLIENT --%>
      <c:if test="${current_user != null && current_user.validated && current_user.company == null && not current_user.admin}">
        <li class="nav-item mx-2">
          <a class="nav-link" href="${baseURL}my_requests"><i class="fa fa-hand-point-up me-2"></i><spring:message htmlEscape="true" code="navbar.user_requests"/></a>
        </li>
      </c:if>

      <%-- ADMIN --%>
      <c:if test="${current_user != null && current_user.validated && current_user.admin}">
        <li class="nav-item mx-2">
          <a class="nav-link" href="${baseURL}admin/users"><i class="fa fa-users me-2"></i><spring:message htmlEscape="true" code="navbar.users"/></a>
        </li>
        <li class="nav-item mx-2">
          <a class="nav-link" href="${baseURL}admin/companies"><i class="fa fa-building me-2"></i><spring:message htmlEscape="true" code="navbar.companies"/></a>
        </li>
      </c:if>

      <%-- DROPDOWN --%>
      <c:if test="${current_user != null}">
        <li class="nav-item dropdown mx-2">
          <a class="nav-link dropdown-toggle" href="${baseURL}profile" role="button" data-bs-toggle="dropdown" aria-expanded="false">
            <i class="fa fa-user me-2"></i><c:out value="${current_user.displayName}"/>
            <c:if test="${!current_user.validated}">
              <small class="bg-danger rounded-pill text-white px-2 py-1 fw-bold ms-2" style="font-size: small"><spring:message htmlEscape="true" code="not_validated"/></small>
            </c:if>
            <c:if test="${current_user.validated && current_user.company != null && !current_user.company.validated}">
              <small class="bg-danger rounded-pill text-white px-2 py-1 fw-bold ms-2" style="font-size: small"><spring:message htmlEscape="true" code="company_not_validated"/></small>
            </c:if>
          </a>
          <ul class="dropdown-menu dropdown-menu-end">
            <li><a class="dropdown-item" href="${baseURL}profile"><i class="fa fa-cog me-2"></i><spring:message htmlEscape="true" code="profile"/></a></li>
            <li><hr class="dropdown-divider"></li>
            <li><a class="dropdown-item" href="${baseURL}logout"><i class="fa fa-power-off me-2"></i><spring:message htmlEscape="true" code="logout"/></a></li>
          </ul>
        </li>
      </c:if>

      <%-- NOT LOGGED IN --%>
      <c:if test="${current_user == null}">
        <li class="nav-item mx-2">
          <a class="nav-link" href="${baseURL}login"><i class="fa fa-sign-in-alt me-2"></i><spring:message htmlEscape="true" code="login"/></a>
        </li>
      </c:if>
    </ul>
  </div>
</nav>

<script>
    document.addEventListener("DOMContentLoaded", function() {
        const currentURL = window.location.href;
        const navbarLinks = document.querySelectorAll(".navbar-nav a.nav-link");

        navbarLinks.forEach((link) => {
            if (currentURL.startsWith(link.href)) {
                link.classList.add("active");
            }
        });
    });
</script>