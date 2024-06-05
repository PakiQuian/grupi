<%@ page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html>
<%@ include file="/templates/head.jsp" %>
<body>
<div class="container">
  <%@ include file="/templates/messages.jsp" %>

  <form>
    <div class="row justify-content-center mb-4">
      <div class="col-xl-4 col-lg-6 col-12">
        <div class="text-center">
          <div class="input-group shadow-sm rounded-2">
            <input type="text" placeholder="<spring:message code="product.search.placeholder"/>" name="search" class="form-control" aria-label="search" value="${param.search}">
            <button class="btn btn-primary button-color"><i class="fa fa-search"></i></button>
            <c:if test="${param.search != null || param.company_id != null || param.product_id != null}">
              <a href="${requestScope['javax.servlet.forward.request_uri']}" title="<spring:message code="remove_filters"/>" class="btn btn-danger"><i class="fa fa-broom"></i></a>
            </c:if>
          </div>
        </div>
      </div>
    </div>

    <div class="row mt-4 justify-content-between">
      <div class="col-lg-3 pe-lg-5 pb-3">
        <div class="mb-3">
          <h5>
            <spring:message code="total"/>: <span class="text-muted"><spring:message code="request.total" arguments="${requests.size()}"/></span>
          </h5>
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
          <h5><spring:message code="filters.product"/></h5>
          <div class="mt-2 input-group shadow-sm">
            <span class="input-group-text"><i class="fa fa-box"></i></span>
            <select name="product_id" class="form-control form-select" aria-label="product">
              <option value="" <c:if test="${param.product_id == null}">selected</c:if>>---------</option>
              <c:forEach items="${products}" var="product">
                <option value="${product.id}" <c:if test="${param.product_id == product.id}">selected</c:if>>
                  <c:out value="${product.name}"/>
                </option>
              </c:forEach>
            </select>
          </div>
        </div>

        <div class="mb-3">
          <h5><spring:message code="pool_status"/></h5>
          <div class="mt-2 input-group shadow-sm">
            <span class="input-group-text"><i class="fa fa-chart-pie"></i></span>
            <select name="pool_status" class="form-control form-select" aria-label="pool_status">
              <option value="" <c:if test="${param.pool_status == ''}">selected</c:if>>---------</option>
              <option value="0" <c:if test="${param.pool_status == '0'}">selected</c:if>><spring:message code="status.waiting"/></option>
              <option value="1" <c:if test="${param.pool_status == '1'}">selected</c:if>><spring:message code="status.delivering"/></option>
              <option value="2" <c:if test="${param.pool_status == '2'}">selected</c:if>><spring:message code="status.paused"/></option>
              <option value="3" <c:if test="${param.pool_status == '3'}">selected</c:if>><spring:message code="status.cancelled"/></option>
              <option value="4" <c:if test="${param.pool_status == '4'}">selected</c:if>><spring:message code="status.finished"/></option>
            </select>
          </div>
        </div>

        <div class="mb-3">
          <h5><spring:message code="request_status"/></h5>
          <div class="mt-2 input-group shadow-sm">
            <span class="input-group-text"><i class="fa fa-chart-pie"></i></span>
            <select name="request_status" class="form-control form-select" aria-label="request_status">
              <option value="" <c:if test="${param.request_status == ''}">selected</c:if>>---------</option>
              <option value="0" <c:if test="${param.request_status == '0'}">selected</c:if>><spring:message code="status.pending"/></option>
              <option value="1" <c:if test="${param.request_status == '1'}">selected</c:if>><spring:message code="status.accepted"/></option>
              <option value="2" <c:if test="${param.request_status == '2'}">selected</c:if>><spring:message code="status.rejected"/></option>
              <option value="3" <c:if test="${param.request_status == '3'}">selected</c:if>><spring:message code="status.delivered"/></option>
            </select>
          </div>
        </div>
      </div>

      <div class="col-lg-9">
        <c:if test="${empty requests}">
          <div class="text-center">
            <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;" alt="Empty list">
            <span class="aesthetic-text"><spring:message code="empty_list"/></span>
          </div>
        </c:if>

        <c:if test="${not empty requests}">
          <c:set var="pool_nexturl" value="my_requests"/>
          <div class="row">
            <c:set var="my_request" value="${0}"/>
            <c:forEach items="${requests}" var="request">
              <c:set value="${request.pool}" var="pool"/>
              <div class="col-md-6 mb-3">
                <%@ include file="/templates/pool_card.jsp" %>
              </div>
            </c:forEach>
          </div>
        </c:if>

      </div>
    </div>
  </form>
</div>
</body>

<script>
    document.querySelectorAll('select').forEach(select => {
        select.addEventListener('change', function() {
            this.form.submit();
        });
    });
</script>
</html>