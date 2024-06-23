<%@ page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix = "fmt" uri = "http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html>
<c:set var="title" value="user.my_products"/>
<%@ include file="/WEB-INF/jsp/templates/head.jsp" %>
<body>
<div class="container">
  <%@ include file="/WEB-INF/jsp/templates/messages.jsp" %>

  <div class="row d-flex justify-content-between">
    <div class="col-8">
      <h2><spring:message code="company_products" arguments="${current_user.company.name}"/></h2>
    </div>
    <div class="col-4 d-flex justify-content-end align-items-center">
      <a class="btn btn-primary button-color" href="${baseURL}products/create"><i
        class="fa fa-circle-plus me-2"></i><spring:message code="product.create"/></a>
    </div>
  </div>

  <hr class="mt-2"/>

  <div class="col-lg-12">
    <c:if test="${empty products.list}">
      <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;" alt="Empty list">
    </c:if>
    <c:if test="${not empty products.list}">
      <div class="row">
        <c:forEach items="${products.list}" var="product">

          <%-- MODAL: Delete product --%>
          <div class="modal fade" id="product${product.id}_deletion" tabindex="-1" aria-hidden="true">
            <div class="modal-dialog">
              <div class="modal-content">
                <div class="modal-header">
                  <h1 class="modal-title fs-5"><spring:message code="delete_product"/></h1>
                  <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                </div>
                <form action="${baseURL}products/${product.id}/delete" method="post">
                  <div class="modal-body">
                    <div class="alert alert-warning">
                      <i class="fa fa-exclamation-triangle me-2"></i><spring:message code="delete_product_confirmation"/>
                    </div>
                  </div>
                  <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">
                      <i class="fa fa-close me-2"></i><spring:message code="back"/>
                    </button>
                    <button class="btn btn-danger">
                      <i class="fa fa-trash me-2"></i><spring:message code="cancel"/>
                    </button>
                  </div>
                </form>
              </div>
            </div>
          </div>

          <div class="col-sm-6 mb-3">
            <c:set var="my_product" value="${0}"/>
            <%@ include file="/WEB-INF/jsp/templates/product_card.jsp" %>
          </div>

        </c:forEach>
      </div>
    </c:if>

    <c:set var="paginator" value="${products}" scope="request"/>
    <%@ include file="/WEB-INF/jsp/templates/page_navigator.jsp" %>
  </div>
</div>
</body>
</html>
