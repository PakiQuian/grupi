<%@page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<%@ include file="/templates/head.jsp" %>
<body>

<div class="container">
  <%@ include file="/templates/messages.jsp" %>

  <a href="<c:if test="${param.nexturl != null}">
                  ${baseURL}<c:out value="${param.nexturl}"/>
                </c:if>
                <c:if test="${param.nexturl == null}">
                  ${baseURL}products
                </c:if>" class="btn btn-link mb-1 text-decoration-none link-color fw-bold"><i
    class="fa fa-angle-left me-2"></i><spring:message
    code="back"/></a>

  <div class="mb-4">
    <div class="card shadow p-0">
      <div class="card-header"><i class="fa fa-circle-info me-2"></i><spring:message code="general_information"/></div>
      <div class="card-body">
        <div class="row">
          <div class="table-responsive col-md-8">
            <table class="table table-striped table-borderless mb-0">
              <tbody>
              <tr>
                <th scope="row" style="width: 50%"><spring:message code="name"/></th>
                <td><c:out value="${product.name}"/></td>
              </tr>
              <tr>
                <th scope="row"><spring:message code="description"/></th>
                <td><c:out value="${product.description}"/></td>
              </tr>
              <tr>
                <th scope="row"><spring:message code="price"/></th>
                <td>$<c:out value="${product.price}"/></td>
              </tr>
              <tr>
                <th scope="row"><spring:message code="company"/></th>
                <td>
                  <a href="${baseURL}companies/${product.company.id}" class="text-decoration-none link-color">
                    <c:out value="${product.company.name}"/>
                  </a>
                </td>
              </tr>
              <tr>
                <th scope="row"><spring:message code="category"/></th>
                <td>
                  <c:out value="${product.category.name}"/>
                </td>
              </tr>
              </tbody>
            </table>
          </div>

          <div class="d-none d-md-flex align-items-center justify-content-center col-md-4">
            <c:if test="${product.imageId != null}">
              <img src="${baseURL}images/${product.imageId}" class="rounded"
                   style="height: 200px; object-fit: cover" alt="Company Image">
            </c:if>
            <c:if test="${product.imageId == null}">
              <img src="${baseURL}media/business.svg" style="height: 200px; object-fit: cover" alt="Company Image">
            </c:if>
          </div>
        </div>
      </div>
    </div>
  </div>


  <c:set var="pool_nexturl" value="product/${product.id}" scope="request"/>

  <div class="mb-4 mt-5">
    <h2>
      <a href="${baseURL}pools?product_id=${product.id}" class="text-decoration-none link-color">
        <spring:message code="product_pools" arguments="${product.name}"/><i class="fa fa-angle-right ms-2"></i>
      </a>
    </h2>
    <hr class="mt-2">
  </div>
  <c:if test="${empty pools.list}">
    <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;"
         alt="Empty list">
  </c:if>
  <c:if test="${!empty pools.list}">
    <div class="row" id="list">
      <c:forEach items="${pools.list}" var="pool">
        <div class="col-sm-6 col-md-4">
          <%@ include file="/templates/pool_card.jsp" %>
        </div>
      </c:forEach>
    </div>
  </c:if>
</div>
</body>
</html>
