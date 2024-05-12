<%@page contentType="text/html;charset=UTF-8"%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<%@ include file="/templates/head.jsp" %>
<body>

<div class="container">
  <%@ include file="/templates/messages.jsp" %>

  <div class="row">
    <div class="col-md-8">

      <a href="<c:if test="${param.nexturl != null}">
                  ${baseURL}<c:out value="${param.nexturl}"/>
                </c:if>
                <c:if test="${param.nexturl == null}">
                  ${baseURL}products
                </c:if>" class="btn btn-link mb-1 text-decoration-none link-color fw-bold"><i
        class="fa fa-angle-left me-2"></i><spring:message
        code="back"/></a>

      <div class="card shadow">
        <div class="card-header d-flex justify-content-between align-items-center">
          <div>
            <i class="fa fa-circle-info me-2"></i><spring:message code="general_information"/>
          </div>
          <div>
            <c:if test="${auth_user.companyId == product.companyId}">
              <a href="${baseURL}products/${product.id}/edit?nexturl=products/${product.id}" class="btn btn-sm btn-success">
                <spring:message code="edit"/>
              </a>
            </c:if>
          </div>
        </div>
        <div class="card-body">
          <div class="table-responsive">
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
                  <a href="${baseURL}companies/${product.company.id}" class="text-decoration-none">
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
        </div>
      </div>
    </div>

    <div class="d-none d-md-block col-md-4">
      <div>
        <img src="${baseURL}images/${product.imageId}" class="w-100 rounded shadow" alt="...">
      </div>
      <c:if test="${auth_user.companyId == product.companyId && empty pools.list}">
        <div class="d-grid">
          <a class="btn btn-primary" href="${baseURL}pools/create?product_id=${product.id}&nexturl=products/${product.id}">
            <spring:message code="pool.create"/>
          </a>
        </div>
      </c:if>

      <c:set var="pool_nexturl" value="products/${product.id}" scope="request"/>
      <div class="row mt-4">
        <c:forEach items="${pools.list}" var="pool">
          <div>
            <c:if test="${product.active}">
              <c:set value="${true}" var="inProductDetail"/>
              <%@ include file="/templates/pool_card_bak.jsp" %>
            </c:if>
          </div>
        </c:forEach>
      </div>
    </div>
  </div>
</div>
</body>
</html>
