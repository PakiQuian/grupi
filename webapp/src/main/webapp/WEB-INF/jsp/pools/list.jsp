<%@page contentType="text/html;charset=UTF-8" %>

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
          <div class="input-group shadow-sm">
            <input type="text" placeholder="<spring:message code="product.search.placeholder"/>" name="search" class="form-control" aria-label="search" value="${param.search}">
            <c:if test="${param.search != null || param.company_id != null || param.price_min != null || param.price_max != null || param.location_id != null || param.category_id != null}">
              <a href="${requestScope['javax.servlet.forward.request_uri']}" class="btn btn-danger"><i class="fa fa-broom"></i></a>
            </c:if>
            <button class="btn btn-primary button-color"><i class="fa fa-search"></i></button>
          </div>
        </div>
      </div>
    </div>

    <div class="row mt-4 justify-content-between">
      <div class="col-lg-3 pe-lg-5 pb-3">
        <div class="mb-3">
          <h5>
            <spring:message code="total"/>: <span class="text-muted"><spring:message code="pools.total" arguments="${pools.totalItems}"/></span>
          </h5>
        </div>

        <div class="mb-3">
          <h5><spring:message code="filters.company"/></h5>
          <div class="mt-2 input-group shadow-sm">
            <span class="input-group-text"><i class="fa fa-building"></i></span>
            <select id="companySelect" name="company_id" class="form-control form-select" aria-label="company">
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
          <h5><spring:message code="price"/></h5>
          <div class="row">
            <div class="col-6">
              <input type="number" placeholder="<spring:message code="min"/>" name="price_min" class="form-control shadow-sm" id="price_min" value="${param.price_min}" aria-label="minimum_price" min="0" />
            </div>
            <div class="col-6">
              <input type="number" placeholder="<spring:message code="max"/>" name="price_max" class="form-control shadow-sm" id="price_max" value="${param.price_max}" aria-label="maximum_price" min="0" />
            </div>
          </div>
        </div>

        <c:if test="${not empty locations}">
          <div class="mb-3">
            <h5><spring:message code="filters.location"/></h5>
            <ul class="m-0 p-0">
              <c:forEach items="${locations}" var="location">
                <c:if test="${location.id != 1}">
                  <li style="list-style: none" class="mx-0 my-1">
                    <a href="${url_without_location_param}location_id=${location.id}" class="text-decoration-none text-muted <c:if test="${param.location_id == location.id}">fw-bold</c:if>">
                      <c:if test="${param.location_id == location.id}"><i class="fa fa-angle-right me-2"></i></c:if><c:out value="${location.name}"/> (<c:out value="${location.poolsCount}"/>)
                    </a>
                  </li>
                </c:if>
              </c:forEach>
            </ul>
            <input type="hidden" value="${param.location_id}" name="location_id"/>
          </div>
        </c:if>

        <c:if test="${not empty categories}">
          <div class="mb-3">
            <h5><spring:message code="filters.category"/></h5>
            <ul class="m-0 p-0">
              <c:forEach items="${categories}" var="category">
                <li style="list-style: none" class="mx-0 my-1">
                  <a href="${url_without_category_param}category_id=${category.id}" class="text-decoration-none text-muted <c:if test="${param.category_id == category.id}">fw-bold</c:if>">
                    <c:if test="${param.category_id == category.id}"><i class="fa fa-angle-right me-2"></i></c:if><spring:message code="category.${category.name}"/> (<c:out value="${category.productsCount}"/>)
                  </a>
                </li>
              </c:forEach>
            </ul>
            <input type="hidden" value="${param.category_id}" name="category_id"/>
          </div>
        </c:if>
      </div>

      <div class="col-lg-9">
        <c:if test="${empty pools.list}">
          <div class="text-center">
            <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;" alt="Empty list">
            <c:if test="${param.search != null || param.company_id != null || param.price_min != null || param.price_max != null || param.location_id != null || param.category_id != null}">
              <a href="${requestScope['javax.servlet.forward.request_uri']}" class="btn btn-danger">
                <i class="fa fa-broom me-2"></i><span><spring:message code="remove_filters"/></span>
              </a>
            </c:if>
            <span class="aesthetic-text"><spring:message code="empty_list"/></span>
          </div>
        </c:if>
        <c:if test="${not empty pools.list}">
          <c:set var="pool_nexturl" value="pools"/>
          <div class="row">
            <c:forEach items="${pools.list}" var="pool">
              <div class="col-6 mb-3">
                <%@ include file="/templates/pool_card.jsp" %>
              </div>
            </c:forEach>
          </div>
        </c:if>

        <c:set var="paginator" value="${pools}" scope="request"/>
        <%@ include file="/templates/page_navigator.jsp" %>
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

  document.addEventListener("DOMContentLoaded", function() {
    var priceMinInput = document.getElementById("price_min");
    var priceMaxInput = document.getElementById("price_max");

    priceMinInput.addEventListener("input", function() {
      priceMaxInput.min = this.value;
    });
  });

</script>
</html>
