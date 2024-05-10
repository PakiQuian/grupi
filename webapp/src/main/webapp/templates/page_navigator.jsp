<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<jsp:useBean id="products" scope="request" type="ar.edu.itba.paw.models.Paginator"/>
<jsp:useBean id="url_with_params" scope="request" type="java.lang.String"/>

<c:if test="${products.lastPage > 0}">
  <div class="mt-4">
    <ul class="pagination justify-content-center">
      <li class="page-item shadow-sm <c:if test="${products.page == 0}">disabled</c:if>">
        <a class="page-link" href="${url_with_params}">
          <span aria-hidden="true">&laquo;</span>
        </a>
      </li>
      <c:forEach begin="${products.page - 3 > 0 ? products.page - 3 : 0}" end="${products.page + 3 < products.lastPage ? products.page + 3 : products.lastPage}" var="i">
        <li class="page-item shadow-sm <c:if test="${products.page == i}">active</c:if>">
          <a class="page-link" href="${url_with_params}page=${i}"><c:out value="${i + 1}"/></a>
        </li>
      </c:forEach>
      <li class="page-item shadow-sm <c:if test="${products.page == products.lastPage}">disabled</c:if>">
        <a class="page-link" href="${url_with_params}page=${products.lastPage}">
          <span aria-hidden="true">&raquo;</span>
        </a>
      </li>
    </ul>
  </div>
</c:if>