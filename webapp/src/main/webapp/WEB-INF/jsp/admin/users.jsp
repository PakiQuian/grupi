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
    <div class="row justify-content-between mb-4">
      <div class="col-3 d-flex justify-content-center">
        <div class="input-group shadow-sm">
          <span class="input-group-text"><i class="fa fa-chart-pie"></i></span>
          <select name="validated" class="form-control form-select" aria-label="validated">
            <option value="" <c:if test="${param.validated == ''}">selected</c:if>><spring:message code="all_status"/></option>
            <option value="true" <c:if test="${param.validated == 'true'}">selected</c:if>><spring:message code="validated"/></option>
            <option value="false" <c:if test="${param.validated == 'false'}">selected</c:if>><spring:message code="not_validated"/></option>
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
            <input type="text" placeholder="<spring:message code="product.search.placeholder"/>" name="search" class="form-control" aria-label="search" value="<c:out value="${param.search}"/>">
            <button class="btn btn-primary button-color"><i class="fa fa-search"></i></button>
            <c:if test="${param.search != null || param.validated != null}">
              <a href="${requestScope['javax.servlet.forward.request_uri']}" title="<spring:message code="remove_filters"/>" class="btn btn-danger"><i class="fa fa-broom"></i></a>
            </c:if>
          </div>
        </div>
      </div>
      <div class="col-3"></div>
    </div>
  </form>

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

  <div class="row mt-4 justify-content-between">
    <div class="col-lg-3 pe-lg-5 pb-3">
<%--        FILTROS--%>
    </div>

    <div class="col-lg-9">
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

      <div class="row mb-4">
        <c:if test="${empty users.list}">
          <div class="col-12 text-center">
            <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;"
                 alt="Empty list">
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
                      <th scope="col"><spring:message code="email"/></th>
                      <th scope="col"><spring:message code="name"/></th>
                      <th scope="col"><spring:message code="user_validated"/></th>
                      <th scope="col"><spring:message code="company_name"/></th>
                    </tr>
                  </thead>
                  <tbody class="table-group-divider">
                    <c:set var="counter" value="${1}"/>
                    <c:forEach items="${users.list}" var="user">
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
</div>
</body>
</html>
