<%@page contentType="text/html;charset=UTF-8"%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html>
<%@ include file="/templates/head.jsp" %>
<body>
<div class="container">
  <%@ include file="/templates/messages.jsp" %>

  <form>
    <div class="modal fade" id="small-filters" tabindex="-1">
      <div class="modal-dialog">
        <div class="modal-content">
          <div class="modal-header">
            <h1 class="modal-title fs-5"><spring:message code="filters"/></h1>
            <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
          </div>
          <div class="modal-body">
            <div class="mb-3">
              <h5><spring:message code="filters.company"/></h5>
              <div class="mt-2 input-group">
                <span class="input-group-text"><i class="fa fa-building"></i></span>
                <select name="company_id" class="form-control form-select" aria-label="company">
                  <option value="" <c:if test="${param.company_id == null}">selected</c:if>>---------</option>
                  <c:forEach items="${companies}" var="company">
                    <option value="${company.id}" <c:if test="${param.company_id == company.id}">selected</c:if>>
                      <c:out value="${company.name}"/>
                    </option>
                  </c:forEach>
                </select>
              </div>
            </div>

            <div class="mb-3">
              <h5><spring:message code="filters.location"/></h5>
              <div class="mt-2 input-group">
                <span class="input-group-text"><i class="fa fa-building"></i></span>
                <select name="location_id" class="form-control form-select" aria-label="location">
                  <option value="" <c:if test="${param.location_id == null}">selected</c:if>>---------</option>
                  <c:forEach items="${locations}" var="location">
                    <option value="${location.id}" <c:if test="${param.location_id == location.id}">selected</c:if>>
                      <c:out value="${location.name}"/>
                    </option>
                  </c:forEach>
                </select>
              </div>
            </div>

            <div class="mb-3">
              <h5><spring:message code="filters.category"/></h5>
              <div class="mt-2 input-group">
                <span class="input-group-text"><i class="fa fa-building"></i></span>
                <select name="category_id" class="form-control form-select" aria-label="category">
                  <option value="" <c:if test="${param.category_id == null}">selected</c:if>>---------</option>
                  <c:forEach items="${categories}" var="category">
                    <option value="${category.id}" <c:if test="${param.category_id == category.id}">selected</c:if>>
                      <c:out value="${category.name}"/>
                    </option>
                  </c:forEach>
                </select>
              </div>
            </div>
          </div>
          <div class="modal-footer">
            <button type="button" class="btn btn-secondary" data-bs-dismiss="modal"><spring:message code="close"/></button>
            <button class="btn btn-primary"><spring:message code="search"/></button>
          </div>
        </div>
      </div>
    </div>

    <div class="row justify-content-center mb-4">
      <div class="col-xl-4 col-lg-6 col-12">
        <div class="text-center">
          <div class="input-group shadow-sm">
            <input type="text" placeholder="<spring:message code="product.search.placeholder"/>" name="search" class="form-control" aria-label="search" value="${param.search}">
            <button type="button" class="btn btn-secondary d-lg-none" data-bs-toggle="modal" data-bs-target="#small-filters"><i class="fa fa-filter"></i></button>
            <button class="btn btn-primary button-color"><i class="fa fa-search"></i></button>
            <c:if test="${param.search != null || param.company_id != null || param.location_id != null || param.category_id != null}">
              <a href="${requestScope['javax.servlet.forward.request_uri']}" class="btn btn-danger"><i class="fa fa-broom"></i></a>
            </c:if>
          </div>
        </div>
      </div>
    </div>

    <div class="row mt-4 justify-content-between">
      <div class="col-lg-3 pe-lg-5 d-none d-lg-inline">
        <div class="mb-3">
          <h5><spring:message code="total"/>: <span class="text-muted"><spring:message code="products.total" arguments="${pools.totalItems}"/></span></h5>
        </div>

        <div class="mb-3">
          <h5><spring:message code="filters.company"/></h5>
          <div class="mt-2 input-group shadow-sm">
            <span class="input-group-text"><i class="fa fa-building"></i></span>
            <select name="company_id" class="form-control form-select" aria-label="company">
              <option value="" <c:if test="${param.company_id == null}">selected</c:if>>---------</option>
              <c:forEach items="${companies}" var="company">
                <option value="${company.id}" <c:if test="${param.company_id == company.id}">selected</c:if>>
                  <c:out value="${company.name}"/>
                </option>
              </c:forEach>
            </select>
          </div>
        </div>

        <div class="mb-3">
          <h5><spring:message code="filters.location"/></h5>
          <ul class="m-0 p-0">
            <c:forEach items="${locations}" var="location">
              <c:if test="${location.id != 1}">
                <li style="list-style: none" class="mx-0 my-1">
                  <a href="${url_without_location_param}location_id=${location.id}" class="text-decoration-none text-muted <c:if test="${param.location_id == location.id}">fw-bold</c:if>">
                    <c:if test="${param.location_id == location.id}"><i class="fa fa-angle-right me-2"></i></c:if>${location.name}
                  </a>
                </li>
              </c:if>
            </c:forEach>
          </ul>
          <input type="hidden" value="${param.location_id}" name="location_id"/>
        </div>

        <div class="mb-3">
          <h5><spring:message code="filters.category"/></h5>
          <ul class="m-0 p-0">
            <c:forEach items="${categories}" var="category">
              <li style="list-style: none" class="mx-0 my-1">
                <a href="${url_without_category_param}category_id=${category.id}" class="text-decoration-none text-muted <c:if test="${param.category_id == category.id}">fw-bold</c:if>">
                  <c:if test="${param.category_id == category.id}"><i class="fa fa-angle-right me-2"></i></c:if><spring:message code="category.${category.name}"/>
                </a>
              </li>
            </c:forEach>
          </ul>
          <input type="hidden" value="${param.category_id}" name="category_id"/>
        </div>
      </div>

      <div class="col-lg-9">
        <c:if test="${empty pools.list}">
          <div class="text-center">
            <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;" alt="Empty list">
            <span class="aesthetic-text"><spring:message code="empty_list"/></span>
          </div>
        </c:if>

        <c:set var="pool_nexturl" value="pools"/>
        <c:forEach items="${pools.list}" var="pool">
          <c:if test="${pool.active}">
            <%@ include file="/templates/pool_card.jsp" %>
          </c:if>
        </c:forEach>

        <c:set var="paginator" value="${pools}" scope="request" />
        <%@ include file="/templates/page_navigator.jsp" %>
      </div>
    </div>
  </form>
</div>
</body>
</html>
