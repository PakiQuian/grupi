<%@page contentType="text/html;charset=UTF-8" %>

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
      <form method="post" action="${baseURL}profile/edit">
        <div class="table-responsive">
          <table class="table table-striped table-borderless mb-0">
            <tbody>
            <tr>
              <th scope="row" style="width: 50%"><spring:message code="email"/></th>
              <td><c:out value="${auth_user.email}"/></td>
            </tr>
            <tr>
              <%--              TODO: cambiar a i18n--%>
              <th scope="row">Location</th>
              <td><c:out value="${auth_user.location.name}"/></td>
            </tr>
            <tr>
              <th scope="row"><spring:message code="first_name"/></th>
              <td><input type="text" name="first_name" value="${auth_user.firstName}"/></td>
            </tr>
            <tr>
              <th scope="row"><spring:message code="last_name"/></th>
              <td><input type="text" name="last_name" value="${auth_user.lastName}"/></td>
            </tr>
            <tr>
              <th scope="row"><spring:message code="preferred_location"/></th>
              <td>
                <div class="mb-3">
                  <label path="locationId" cssClass="form-label"><spring:message code="preferred_location"/></label>
                  <select name="prefered_location" class="form-select form-control" required="required">
                    <option value="-1" label="---------"/>
                    <c:forEach items="${locations}" var="location">
                      <option value="${location.id}" label="${location.name}" <c:if test="${location.id eq auth_user.locationId}">selected</c:if> />
                    </c:forEach>
                  </select>
                  <errors path="locationId" cssClass="text-danger" element="p"/>
                </div>
              </td>
            </tr>
            </tbody>
          </table>
        </div>
        <button type="submit" class="btn btn-primary"><spring:message code="save"/></button>
      </form>
    </div>
  </div>
  <c:if test="${auth_user.companyId == null}">
    <c:set var="pool_nexturl" value="profile" scope="request"/>
    <div class="col-lg-8">
      <c:if test="${empty requests}">
        <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;" alt="Empty list">
      </c:if>
      <div class="row" id="list">
        <c:forEach items="${requests}" var="request">
          <div class="col-md-4 col-sm-6">
            <c:set var="pool" value="${request.pool}"/>
            <c:set var="inProfile" value="true"/>
            <%@ include file="/templates/pool_card.jsp" %>
          </div>
        </c:forEach>
      </div>
    </div>
  </c:if>

  <c:if test="${auth_user.companyId != null}">
    <c:set var="pool_nexturl" value="profile" scope="request"/>
    <h1><spring:message code="my_pools"/></h1>
    <div class="col-lg-8">
      <c:if test="${empty pools.list}">
        <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;" alt="Empty list">
      </c:if>
      <div class="row" id="list">
        <c:forEach items="${pools.list}" var="pool">
          <div class="col-md-4 col-sm-6">
            <%@ include file="/templates/pool_card.jsp" %>
          </div>
        </c:forEach>
      </div>
    </div>

    <h1>Finished pools</h1>
    <div class="col-lg-8">
      <c:if test="${empty finishedPools.list}">
        <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;" alt="Empty list">
      </c:if>
      <div class="row" id="list">
        <c:forEach items="${finishedPools.list}" var="pool">
          <div class="col-md-4 col-sm-6">
            <%@ include file="/templates/pool_card.jsp" %>
          </div>
        </c:forEach>
      </div>
    </div>

    <h1>Canceled pools</h1>
    <div class="col-lg-8">
      <c:if test="${empty canceledPools.list}">
        <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;" alt="Empty list">
      </c:if>
      <div class="row" id="list">
        <c:forEach items="${canceledPools.list}" var="pool">
          <div class="col-md-4 col-sm-6">
            <%@ include file="/templates/pool_card.jsp" %>
          </div>
        </c:forEach>
      </div>
    </div>

    <c:set var="pool_nexturl" value="profile" scope="request"/>
    <h1><spring:message code="my_products"/></h1>
    <div class="col-lg-8">
      <c:if test="${empty products.list}">
        <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;" alt="Empty list">
      </c:if>
      <div class="row" id="list">
        <c:forEach items="${products.list}" var="product">
          <div class="col-sm-6">
            <%@ include file="/templates/product_card.jsp" %>
          </div>
        </c:forEach>
      </div>
    </div>
  </c:if>
</div>
</body>
</html>
