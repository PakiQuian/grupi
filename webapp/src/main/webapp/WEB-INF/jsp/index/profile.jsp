<%@page contentType="text/html;charset=UTF-8"%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<%@ include file="/templates/head.jsp" %>
<body>

<div class="container">
  <%@ include file="/templates/messages.jsp" %>

  <div class="card shadow">
    <div class="card-header d-flex justify-content-between align-items-center">
      <div>
        <i class="fa fa-circle-info me-2"></i><spring:message code="general_information"/>
      </div>
      <div>
        <a href="${baseURL}change_password" class="btn btn-sm btn-danger"><spring:message code="change_password"/></a>
      </div>
    </div>
    <div class="card-body">
      <div class="table-responsive">
        <table class="table table-striped table-borderless mb-0">
          <tbody>
          <tr>
            <th scope="row" style="width: 50%"><spring:message code="email"/></th>
            <td><c:out value="${auth_user.email}"/></td>
          </tr>
          <tr>
            <th scope="row"><spring:message code="full_name"/></th>
            <td><c:out value="${auth_user.firstName} ${auth_user.lastName}"/></td>
          </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</div>
</body>
</html>
