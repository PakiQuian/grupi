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
          <tr>
            <!-- TODO: Join location and user -->
            <th scope="row"><spring:message code="prefered_location"/></th>
            <td><c:out value="${auth_user.locationId}"/></td>
          </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
  <c:if test="${auth_user.companyId==null}">
    <div class="col-lg-8">
      <c:if test="${empty requests}">
        <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;" alt="Empty list">
      </c:if>
      <div class="row" id="list">
        <c:forEach items="${requests}" var="list">
          <div class="col-md-4 col-sm-6">
            <c:set var="pool" value="${list.pool}" />
            <c:set var="quantity" value="${list.quantity}" />
            <c:set var="request" value="${list}" />
            <c:set var="inProfile" value="true" />
            <%@ include file="/templates/pool_card.jsp" %>
          </div>
        </c:forEach>
      </div>
    </div>
  </c:if>

  <c:if test="${auth_user.companyId!=null}">
    <h1><spring:message code="my_pools"/></h1>
    <div class="col-lg-8">
      <c:if test="${empty pools}">
        <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;" alt="Empty list">
      </c:if>
      <div class="row" id="list">
        <c:forEach items="${pools}" var="pool">
          <div class="col-md-4 col-sm-6">
            <%@ include file="/templates/pool_card.jsp" %>
          </div>
        </c:forEach>
      </div>
    </div>

    <h1><spring:message code="my_products"/></h1>
    <div class="col-lg-8">
      <c:if test="${empty products}">
        <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;" alt="Empty list">
      </c:if>
      <div class="row" id="list">
        <c:forEach items="${products}" var="product">
          <div class="col-sm-6">
            <%@ include file="/templates/product_card.jsp" %>
          </div>
        </c:forEach>
      </div>
    </div>

  </c:if>



</div>
<script>


</script>
</body>
</html>
