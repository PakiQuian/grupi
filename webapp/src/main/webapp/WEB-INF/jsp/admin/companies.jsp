<%@ page contentType="text/html;charset=UTF-8"%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html>
<c:set var="title" value="admin.companies"/>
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
    <div>
      <div class="mb-4">
        <c:if test="${empty companies.list}">
          <div class="text-center">
            <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;"
                 alt="Empty list">
          </div>
        </c:if>

        <c:if test="${not empty companies.list}">
          <div class="card shadow">
            <div class="card-body">
              <div class="table-responsive">
                <table class="table">
                  <thead>
                    <tr>
                      <th scope="col">#</th>
                      <th scope="col"><spring:message htmlEscape="true" code="name"/></th>
                      <th scope="col"><spring:message htmlEscape="true" code="email"/></th>
                      <th scope="col"><spring:message htmlEscape="true" code="cbu"/></th>
                      <th scope="col"><spring:message htmlEscape="true" code="phone"/></th>
                      <th scope="col"><spring:message htmlEscape="true" code="address"/></th>
                      <th scope="col"><spring:message htmlEscape="true" code="owner"/></th>
                      <th scope="col"><spring:message htmlEscape="true" code="company_validated"/></th>
                      <th scope="col"><spring:message htmlEscape="true" code="actions"/></th>
                    </tr>
                  </thead>
                  <tbody class="table-group-divider">
                    <c:set var="counter" value="${1}"/>
                    <c:forEach items="${companies.list}" var="company">

                      <%--  MODAL: Validate Company  --%>
                      <c:if test="${not company.validated}">
                        <div class="modal fade" id="company<c:out value="${company.id}"/>_validate" tabindex="-1" aria-hidden="true">
                          <div class="modal-dialog">
                            <div class="modal-content">
                              <div class="modal-header">
                                <h1 class="modal-title fs-5"><spring:message htmlEscape="true" code="validate_company"/></h1>
                                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                              </div>
                              <form action="${baseURL}admin/companies/${company.id}/validate" method="post">
                                <div class="modal-body">
                                  <div class="alert alert-warning">
                                    <i class="fa fa-exclamation-triangle me-2"></i><spring:message htmlEscape="true" code="validate_company_confirmation"/>
                                  </div>
                                </div>
                                <div class="modal-footer">
                                  <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">
                                    <i class="fa fa-close me-2"></i><spring:message htmlEscape="true" code="back"/>
                                  </button>
                                  <button type="submit" class="btn btn-success">
                                    <i class="fa fa-check me-2"></i><spring:message htmlEscape="true" code="validate"/>
                                  </button>
                                </div>
                              </form>
                            </div>
                          </div>
                        </div>
                      </c:if>

                      <tr>
                        <th scope="row" class="align-middle"><c:out value="${counter}"/></th>
                        <td class="align-middle"><c:out value="${company.name}"/></td>
                        <td class="align-middle"><c:out value="${company.email}"/></td>
                        <td class="align-middle">
                          <c:if test="${company.cbu == ''}">
                            <span class="text-danger"><spring:message htmlEscape="true" code="not_set"/></span>
                          </c:if>
                          <c:if test="${company.cbu != ''}">
                            <c:out value="${company.cbu}"/>
                          </c:if>
                        </td>
                        <td class="align-middle"><c:out value="${company.phone}"/></td>
                        <td class="align-middle"><c:out value="${company.address}"/></td>
                        <td class="align-middle">
                          <a href="${baseURL}admin/users?search=<c:out value="${company.owner.email}"/>" class="link-color text-decoration-none">
                            <c:out value="${company.owner.displayName}"/>
                          </a>
                        </td>
                        <td class="align-middle">
                          <c:if test="${company.validated}">
                            <div class="d-flex gap-2">
                              <i class="fa fa-check text-success"></i>
                            </div>
                          </c:if>
                          <c:if test="${not company.validated}">
                            <div class="d-flex gap-2">
                              <i class="fa fa-xmark text-danger"></i>
                            </div>
                          </c:if>
                        </td>
                        <td class="align-middle">
                          <c:if test="${not company.validated}">
                            <div class="d-flex gap-2">
                              <button type="button" class="btn btn-success" data-bs-toggle="modal" data-bs-target="#company<c:out value="${company.id}"/>_validate" title="<spring:message htmlEscape="true" code="validate"/>">
                                <i class="fa fa-building-circle-check"></i>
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

      <c:set var="paginator" value="${companies}" scope="request" />
      <%@ include file="/WEB-INF/jsp/templates/page_navigator.jsp" %>
    </div>
  </div>
</div>
</body>
</html>
