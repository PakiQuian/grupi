<%@ page contentType="text/html;charset=UTF-8"%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html>
<c:set var="title" value="admin.users"/>
<%@ include file="/WEB-INF/jsp/templates/head.jsp" %>
<body>
<div class="container">
  <%@ include file="/WEB-INF/jsp/templates/messages.jsp" %>

  <form>
    <div class="row justify-content-between mb-4">
      <div class="col-3 d-flex justify-content-center">
        <div class="input-group shadow-sm">
          <span class="input-group-text"><i class="fa fa-chart-pie"></i></span>
          <select name="validated" class="form-control form-select" aria-label="validated">
            <option value="" <c:if test="${param.validated == ''}">selected</c:if>><spring:message htmlEscape="true" code="all_status"/></option>
            <option value="true" <c:if test="${param.validated == 'true'}">selected</c:if>><spring:message htmlEscape="true" code="validated"/></option>
            <option value="false" <c:if test="${param.validated == 'false'}">selected</c:if>><spring:message htmlEscape="true" code="not_validated"/></option>
          </select>
        </div>
      </div>
      <script>
          document.querySelectorAll('select').forEach(select => {
              select.addEventListener('change', function() {
                  this.form.submit();
              });
          });
      </script>

      <div class="col-5">
        <div class="text-center">
          <div class="input-group shadow-sm rounded-2">
            <input type="text" placeholder="<spring:message htmlEscape="true" code="product.search.placeholder"/>" name="search" class="form-control" aria-label="search" value="<c:out value="${param.search}"/>">
            <button class="btn btn-primary button-color"><i class="fa fa-search"></i></button>
            <c:if test="${param.search != null || param.validated != null}">
              <a href="${requestScope['javax.servlet.forward.request_uri']}" title="<spring:message htmlEscape="true" code="remove_filters"/>" class="btn btn-danger"><i class="fa fa-broom"></i></a>
            </c:if>
          </div>
        </div>
      </div>
      <div class="col-3"></div>
    </div>
  </form>

  <div class="mt-4 justify-content-between">

    <div class="mb-4">

      <c:if test="${empty users.list}">
        <div class="text-center">
          <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;" alt="Empty list">
        </div>
      </c:if>

      <c:if test="${not empty users.list}">
        <div class="card shadow">
          <div class="card-body">
            <div class="table-responsive">
              <table class="table">
                <thead>
                <tr>
                  <th scope="col">#</th>
                  <th scope="col"><spring:message htmlEscape="true" code="email"/></th>
                  <th scope="col"><spring:message htmlEscape="true" code="name"/></th>
                  <th scope="col"><spring:message htmlEscape="true" code="user_validated"/></th>
                  <th scope="col"><spring:message htmlEscape="true" code="company_name"/></th>
                  <th scope="col"><spring:message htmlEscape="true" code="block_level"/></th>
                  <th scope="col"><spring:message htmlEscape="true" code="block_until"/></th>
                  <th scope="col"><spring:message htmlEscape="true" code="reports"/></th>
                  <th scope="col"><spring:message htmlEscape="true" code="actions"/></th>
                </tr>
                </thead>
                <tbody class="table-group-divider">
                <c:set var="counter" value="${1}"/>
                <c:forEach items="${users.list}" var="user">

                  <%--  MODAL: Block User  --%>
                  <c:if test="${user.company == null && user.blockLevel != 4}">
                    <div class="modal fade" id="user<c:out value="${user.id}"/>_block" tabindex="-1" aria-hidden="true">
                      <div class="modal-dialog">
                        <div class="modal-content">
                          <div class="modal-header">
                            <h1 class="modal-title fs-5"><spring:message htmlEscape="true" code="block_user"/></h1>
                            <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                          </div>
                          <form action="${baseURL}admin/users/${user.id}/block" method="post">
                            <div class="modal-body">
                              <div class="alert alert-warning">
                                <i class="fa fa-exclamation-triangle me-2"></i><spring:message htmlEscape="true" code="block_user_confirmation"/>
                              </div>
                            </div>
                            <div class="modal-footer">
                              <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">
                                <i class="fa fa-close me-2"></i><spring:message htmlEscape="true" code="back"/>
                              </button>
                              <button type="submit" class="btn btn-danger">
                                <i class="fa fa-ban me-2"></i><spring:message htmlEscape="true" code="block"/>
                              </button>
                            </div>
                          </form>
                        </div>
                      </div>
                    </div>
                  </c:if>

                  <tr>
                    <th scope="row" class="align-middle"><c:out value="${counter}"/></th>
                    <td class="align-middle"><c:out value="${user.email}"/></td>
                    <td class="align-middle">
                      <c:if test="${empty user.fullName}">
                        ---
                      </c:if>
                      <c:if test="${not empty user.fullName}">
                        <c:out value="${user.fullName}"/>
                      </c:if>
                    </td>
                    <td class="align-middle">
                      <c:if test="${user.validated}">
                        <div class="d-flex gap-2">
                          <i class="fa fa-check text-success"></i>
                        </div>
                      </c:if>
                      <c:if test="${not user.validated}">
                        <div class="d-flex gap-2">
                          <i class="fa fa-xmark text-danger"></i>
                        </div>
                      </c:if>
                    </td>
                    <td class="align-middle">
                      <c:if test="${user.company == null}">
                        ---
                      </c:if>
                      <c:if test="${user.company != null}">
                        <a href="${baseURL}companies/${user.company.id}" class="link-color text-decoration-none">
                          <c:out value="${user.company.name}"/>
                        </a>
                      </c:if>
                    </td>
                    <td class="align-middle"><c:out value="${user.blockLevel}"/></td>
                    <td class="align-middle">
                      <c:if test="${user.blockLevel == 0}">
                        <span class="text-success"><spring:message htmlEscape="true" code="not_blocked"/></span>
                      </c:if>
                      <c:if test="${user.blockLevel != 0}">
                        <fmt:formatDate type="both" timeStyle="short" value="${user.blockedUntil}"/>
                      </c:if>
                      <c:if test="${user.blockLevel == 4}">
                        <span class="text-danger"><spring:message htmlEscape="true" code="blocked_permanently"/></span>
                      </c:if>
                    </td>
                    <td class="align-middle">
                      <c:if test="${empty user.reports}">
                        <span class="text-success"><spring:message htmlEscape="true" code="no_reports"/></span>
                      </c:if>
                      <c:if test="${not empty user.reports}">
                        <a href="${baseURL}see_reports/${user.id}" class="link-color text-decoration-none">
                          <spring:message htmlEscape="true" code="show"/>
                        </a>
                      </c:if>
                    </td>
                    <td class="align-middle">
                      <c:if test="${user.company == null && user.blockLevel != 4}">
                        <div class="d-flex gap-2">
                          <button type="button" class="btn btn-danger" data-bs-toggle="modal" data-bs-target="#user<c:out value="${user.id}"/>_block" title="<spring:message htmlEscape="true" code="block_user"/>">
                            <i class="fa fa-user-slash"></i>
                          </button>
                        </div>
                      </c:if>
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

    </div>

    <c:set var="paginator" value="${users}" scope="request" />
    <%@ include file="/WEB-INF/jsp/templates/page_navigator.jsp" %>

  </div>
</div>
</body>
</html>
