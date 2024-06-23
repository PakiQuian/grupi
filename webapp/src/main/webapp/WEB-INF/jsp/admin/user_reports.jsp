<%@page contentType="text/html;charset=UTF-8"%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html>
<c:set var="title" value="products.list"/>
<%@ include file="/WEB-INF/jsp/templates/head.jsp" %>
<body>
<div class="container">
  <%@ include file="/WEB-INF/jsp/templates/messages.jsp" %>

  <div class="mt-4 justify-content-between">

    <div class="mb-4">
      <div class="card shadow">

      <c:if test="${empty user.reports}">
        <div class="card-header">
          <h2>
            <spring:message code="no_reports_for_user" arguments="${user.email}"/>
          </h2>
        </div>
        <div class="text-center">
          <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;"
               alt="Empty list">
        </div>
      </c:if>

      <c:if test="${not empty user.reports}">
          <div class="card-header">
            <h2>
              <spring:message code="reports_for_user" arguments="${user.email}"/>
            </h2>
          </div>
          <div class="card-body">
            <div class="table-responsive">
              <table class="table">
                <thead>
                <tr>
                  <th scope="col">#</th>
                  <th scope="col"><spring:message code="company"/></th>
                  <th scope="col"><spring:message code="description"/></th>
                  <th scope="col"><spring:message code="created_at"/></th>
                </tr>
                </thead>
                <tbody class="table-group-divider">
                <c:set var="counter" value="${1}"/>
                <c:forEach items="${user.reports}" var="report">

                  <tr>
                    <th scope="row" class="align-middle"><c:out value="${counter}"/></th>
                    <td class="align-middle"><c:out value="${report.company.name}"/></td>
                    <td class="align-middle"><c:out value="${report.description}"/></td>
                    <td class="align-middle"><c:out value="${report.createdAt.toLocaleString()}"/></td>
                  </tr>

                  <c:set var="counter" value="${counter + 1}"/>
                </c:forEach>
                </tbody>
              </table>
            </div>
          </div>
        </div>
      </c:if>

    </div>

  </div>
</div>
</body>
</html>
