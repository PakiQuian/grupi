<%@ page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html>
<c:set var="title" value="admin.user_reports"/>
<%@ include file="/WEB-INF/jsp/templates/head.jsp" %>
<body>
<div class="container">
  <%@ include file="/WEB-INF/jsp/templates/messages.jsp" %>

  <div class="mt-4 justify-content-between">
    <div class="mb-4">

      <c:if test="${empty reports.list}">
        <div class="text-center">
          <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;" alt="Empty list">
          <span class="fw-bold" style="text-transform: uppercase"><spring:message htmlEscape="true" code="no_reports_for_user" arguments="${user.email}"/></span>
        </div>
      </c:if>

      <c:if test="${not empty reports.list}">
        <h3 class="text-center my-4 fw-bold"><spring:message htmlEscape="true" code="reports_for_user" arguments="${user.email}"/></h3>

        <div class="d-flex justify-content-end mb-3">
          <div class="dropdown">
            <div class="filter-toggle rounded-pill py-1 px-3" data-bs-toggle="dropdown" aria-expanded="false">
              <i class="fa fa-filter me-2"></i><span class="fw-bold me-1"><spring:message htmlEscape="true" code="order_by"/>:</span>
              <c:if test="${param.order_by == 'createdAt' && param.desc == false}">
                <i class="fa fa-arrow-down-a-z me-1"></i><spring:message htmlEscape="true" code="creation_date"/> (<spring:message htmlEscape="true" code="asc"/>)
              </c:if>
              <c:if test="${(param.order_by == null || param.order_by == 'createdAt') && (param.desc == null || param.desc == true)}">
                <i class="fa fa-arrow-down-z-a me-1"></i><spring:message htmlEscape="true" code="creation_date"/> (<spring:message htmlEscape="true" code="desc"/>)
              </c:if>
            </div>
            <ul class="dropdown-menu dropdown-menu-end shadow">
              <li>
                <a class="dropdown-item <c:if test="${param.order_by == 'createdAt' && param.desc == false}">active</c:if>" href="<c:out value="${url_without_order_param}"/>order_by=createdAt&desc=false">
                  <i class="fa fa-arrow-down-a-z me-2"></i><spring:message htmlEscape="true" code="creation_date"/> (<spring:message htmlEscape="true" code="asc"/>)
                </a>
              </li>
              <li>
                <a class="dropdown-item <c:if test="${(param.order_by == null || param.order_by == 'createdAt') && (param.desc == null || param.desc == true)}">active</c:if>" href="<c:out value="${url_without_order_param}"/>order_by=createdAt">
                  <i class="fa fa-arrow-down-z-a me-2"></i><spring:message htmlEscape="true" code="creation_date"/> (<spring:message htmlEscape="true" code="desc"/>)
                </a>
              </li>
            </ul>
          </div>
        </div>

        <div class="card shadow">
          <div class="card-body">
            <div class="table-responsive">
              <table class="table">
                <thead>
                <tr>
                  <th scope="col">#</th>
                  <th scope="col" class="col-2"><spring:message htmlEscape="true" code="company"/></th>
                  <th scope="col" class="col-7"><spring:message htmlEscape="true" code="description"/></th>
                  <th scope="col" class="col-2"><spring:message htmlEscape="true" code="created_at"/></th>
                </tr>
                </thead>
                <tbody class="table-group-divider">
                <c:set var="counter" value="${1}"/>
                <c:forEach items="${reports.list}" var="report">
                  <tr>
                    <th scope="row" class="align-middle"><c:out value="${counter}"/></th>
                    <td class="align-middle"><c:out value="${report.company.name}"/></td>
                    <td class="align-middle"><c:out value="${report.description}"/></td>
                    <td class="align-middle">
                      <fmt:formatDate type="both" timeStyle="short" value="${report.createdAt}"/>
                    </td>
                  </tr>
                  <c:set var="counter" value="${counter + 1}"/>
                </c:forEach>
                </tbody>
              </table>
            </div>
          </div>
        </div>
      </c:if>

      <c:set var="paginator" value="${reports}" scope="request"/>
      <%@ include file="/WEB-INF/jsp/templates/page_navigator.jsp" %>
    </div>
  </div>
</body>
</html>
