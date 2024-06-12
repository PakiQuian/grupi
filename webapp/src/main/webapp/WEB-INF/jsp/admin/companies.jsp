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
  <form>
<%--    <div class="row justify-content-center mb-4">--%>
<%--      <div class="col-xl-4 col-lg-6 col-12">--%>
<%--        <div class="text-center">--%>
<%--          <div class="input-group shadow-sm rounded-2">--%>
<%--            <input type="text" placeholder="<spring:message code="product.search.placeholder"/>" name="search" class="form-control" aria-label="search" value="<c:out value="${param.search}"/>">--%>
<%--            <button class="btn btn-primary button-color"><i class="fa fa-search"></i></button>--%>
<%--            <c:if test="${param.search != null || param.company_id != null || param.price_min != null || param.price_max != null || param.category_id != null || param.order_by != null || param.desc != null}">--%>
<%--              <a href="${requestScope['javax.servlet.forward.request_uri']}" title="<spring:message code="remove_filters"/>" class="btn btn-danger"><i class="fa fa-broom"></i></a>--%>
<%--            </c:if>--%>
<%--          </div>--%>
<%--        </div>--%>
<%--      </div>--%>
<%--    </div>--%>

    <div class="mt-4 justify-content-between">
<%--      <div class="col-lg-3 pe-lg-5 pb-3">--%>
<%--        FILTROS--%>
<%--      </div>--%>

      <div>
<%--        <div class="d-flex justify-content-end mb-3">--%>
<%--          <div class="dropdown">--%>
<%--            <div class="filter-toggle rounded-pill py-1 px-3" data-bs-toggle="dropdown" aria-expanded="false">--%>
<%--              <i class="fa fa-filter me-2"></i><span class="fw-bold me-1"><spring:message code="order_by"/>:</span>--%>
<%--            </div>--%>
<%--            <ul class="dropdown-menu dropdown-menu-end shadow">--%>
<%--            </ul>--%>
<%--          </div>--%>
<%--        </div>--%>

<%--        <c:if test="${empty users}">--%>
<%--          <div class="text-center">--%>
<%--            <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;" alt="Empty list">--%>
<%--            <c:if test="${param.search != null || param.company_id != null || param.price_min != null || param.price_max != null || param.location_id != null || param.category_id != null}">--%>
<%--              <a href="${requestScope['javax.servlet.forward.request_uri']}" class="btn btn-danger shadow-sm">--%>
<%--                <i class="fa fa-broom me-2"></i><span><spring:message code="remove_filters"/></span>--%>
<%--              </a>--%>
<%--            </c:if>--%>
<%--            <span class="aesthetic-text"><spring:message code="empty_list"/></span>--%>
<%--          </div>--%>
<%--        </c:if>--%>

        <div class="mb-4">
          <c:if test="${empty companies}">
            <div class="text-center">
              <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;"
                   alt="Empty list">
            </div>
          </c:if>

          <c:if test="${not empty companies}">
            <div class="card shadow">
              <div class="card-body">
                <div class="table-responsive">
                  <table class="table">
                    <thead>
                      <tr>
                        <th scope="col">#</th>
                        <th scope="col"><spring:message code="name"/></th>
                        <th scope="col"><spring:message code="email"/></th>
                        <th scope="col"><spring:message code="cbu"/></th>
                        <th scope="col"><spring:message code="phone"/></th>
                        <th scope="col"><spring:message code="address"/></th>
                        <th scope="col"><spring:message code="owner"/></th>
                        <th scope="col"><spring:message code="company_validated"/></th>
                        <th scope="col"><spring:message code="actions"/></th>
                      </tr>
                    </thead>
                    <tbody class="table-group-divider">
                      <c:set var="counter" value="${1}"/>
                      <c:forEach items="${companies}" var="company">

                        <%--  MODAL: Validate Company  --%>
                        <c:if test="${not company.validated}">
                          <div class="modal fade" id="company<c:out value="${company.id}"/>_validate" tabindex="-1" aria-hidden="true">
                            <div class="modal-dialog">
                              <div class="modal-content">
                                <div class="modal-header">
                                  <h1 class="modal-title fs-5"><spring:message code="validate_company"/></h1>
                                  <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                                </div>
                                <form action="${baseURL}admin/companies/${company.id}/validate" method="post">
                                  <div class="modal-body">
                                    <div class="alert alert-warning">
                                      <i class="fa fa-exclamation-triangle me-2"></i><spring:message code="validate_company_confirmation"/>
                                    </div>
                                  </div>
                                  <div class="modal-footer">
                                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">
                                      <i class="fa fa-close me-2"></i><spring:message code="back"/>
                                    </button>
                                    <button type="submit" class="btn btn-success">
                                      <i class="fa fa-check me-2"></i><spring:message code="validate"/>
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
                              <span class="text-danger"><spring:message code="not_set"/></span>
                            </c:if>
                            <c:if test="${company.cbu != ''}">
                              <c:out value="${company.cbu}"/>
                            </c:if>
                          </td>
                          <td class="align-middle"><c:out value="${company.phone}"/></td>
                          <td class="align-middle"><c:out value="${company.address}"/></td>
                          <td class="align-middle"><c:out value="${company.owner.displayName}"/></td>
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
                                <button type="button" class="btn btn-success" data-bs-toggle="modal" data-bs-target="#company<c:out value="${company.id}"/>_validate" title="<spring:message code="validate"/>">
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

<%--        PAGINATOR--%>
<%--        <c:set var="paginator" value="${products}" scope="request" />--%>
<%--        <%@ include file="/WEB-INF/jsp/templates/page_navigator.jsp" %>--%>
      </div>
    </div>
  </form>
</div>
</body>
</html>
