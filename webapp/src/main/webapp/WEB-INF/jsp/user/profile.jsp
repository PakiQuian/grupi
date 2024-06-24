<%@page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<c:set var="title" value="user.profile"/>
<%@ include file="/WEB-INF/jsp/templates/head.jsp" %>
<body>
<div class="container">
  <%@ include file="/WEB-INF/jsp/templates/messages.jsp" %>

  <div class="card shadow">
    <div class="card-header">
      <i class="fa fa-circle-info me-2"></i><spring:message htmlEscape="true" code="general_information"/>
    </div>
    <div class="card-body">
      <div class="table-responsive">
        <table class="table table-striped table-borderless mb-0">
          <tbody>
          <tr>
            <th scope="row" style="width: 50%"><spring:message htmlEscape="true" code="email"/></th>
            <td><c:out value="${current_user.email}"/></td>
          </tr>
          <tr>
            <th scope="row"><spring:message htmlEscape="true" code="first_name"/></th>
            <td>
              <c:if test="${empty current_user.firstName}">
                ---
              </c:if>
              <c:if test="${not empty current_user.firstName}">
                <c:out value="${current_user.firstName}"/>
              </c:if>
            </td>
          </tr>
          <tr>
            <th scope="row"><spring:message htmlEscape="true" code="last_name"/></th>
            <td>
              <c:if test="${empty current_user.lastName}">
                ---
              </c:if>
              <c:if test="${not empty current_user.lastName}">
                <c:out value="${current_user.lastName}"/>
              </c:if>
            </td>
          </tr>
          <tr>
            <th scope="row"><spring:message htmlEscape="true" code="preferred_location"/></th>
            <td><c:out value="${current_user.location.name}"/></td>
          </tr>
          </tbody>
        </table>
      </div>

      <div class="row">
        <div class="col">
          <div class="d-grid mt-4">
            <a href="${baseURL}profile/edit" class="btn btn-primary button-color">
              <i class="fa fa-edit me-2"></i><spring:message htmlEscape="true" code="edit_profile"/>
            </a>
          </div>
        </div>
        <div class="col">
          <div class="d-grid mt-4">
            <a href="${baseURL}profile/change_password" class="btn btn-danger">
              <i class="fa fa-skull me-2"></i><spring:message htmlEscape="true" code="change_password"/>
            </a>
          </div>
        </div>
        <c:if test="${current_user.validated == false}">
          <div class="col">
            <div class="d-grid mt-4">
              <a href="${baseURL}profile/resend_token" class="btn btn-warning">
                <i class="fa fa-envelope me-2"></i><spring:message htmlEscape="true" code="resend_token_email"/>
              </a>
            </div>
          </div>
        </c:if>
      </div>
    </div>
  </div>

  <c:if test="${current_user.company != null}">
    <div class="card shadow mt-4">
      <div class="card-header">
        <i class="fa fa-building me-2"></i><spring:message htmlEscape="true" code="my_company"/>
      </div>
      <div class="card-body">
        <c:set var="company" value="${current_user.company}" scope="request"/>
        <div class="row">
          <div class="table-responsive col-md-8">
            <table class="table table-striped table-borderless mb-0">
              <tbody>
              <tr>
                <th scope="row" style="width: 50%"><spring:message htmlEscape="true" code="name"/></th>
                <td><c:out value="${company.name}"/></td>
              </tr>
              <tr>
                <th scope="row"><spring:message htmlEscape="true" code="address"/></th>
                <td><c:out value="${company.address}"/></td>
              </tr>
              <tr>
                <th scope="row"><spring:message htmlEscape="true" code="email"/></th>
                <td><c:out value="${company.email}"/></td>
              </tr>
              <tr>
                <th scope="row"><spring:message htmlEscape="true" code="phone"/></th>
                <td><c:out value="${company.phone}"/></td>
              </tr>
              <tr>
                <th scope="row"><spring:message htmlEscape="true" code="cbu"/></th>
                <td>
                  <c:if test="${company.cbu == ''}">
                    <span class="text-danger"><spring:message htmlEscape="true" code="not_set"/></span>
                  </c:if>
                  <c:if test="${company.cbu != ''}">
                    <c:out value="${company.cbu}"/>
                  </c:if>
                </td>
              </tr>
              </tbody>
            </table>
          </div>
          <div class="d-none d-md-flex align-items-center justify-content-center col-md-4">
            <c:if test="${company.documentId != null}">
              <img src="${baseURL}images/${company.documentId}" class="rounded card-img-bottom" style="height: 200px; object-fit: cover" alt="Company Image">
            </c:if>
            <c:if test="${company.documentId == null}">
              <img src="${baseURL}media/business.svg" style="height: 200px; object-fit: cover" alt="Company Image">
            </c:if>
          </div>
        </div>
      </div>
      <div class="d-grid m-3">
        <a href="${baseURL}profile/edit/company" class="btn btn-primary button-color">
          <i class="fa fa-edit me-2"></i><spring:message htmlEscape="true" code="edit_company"/>
        </a>
      </div>
    </div>
  </c:if>
</div>
</body>
</html>
