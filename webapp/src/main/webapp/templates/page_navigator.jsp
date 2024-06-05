<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<jsp:useBean id="paginator" scope="request" type="ar.edu.itba.paw.models.paginator.Paginator"/>
<jsp:useBean id="url_without_page_param" scope="request" type="java.lang.String"/>

<c:set var="page_attr" value="${page_attr == null ? 'page' : page_attr}"/>

<c:if test="${paginator.lastPage > 0}">
  <div class="mt-4">
    <ul class="pagination justify-content-center">
      <li class="page-item shadow-sm <c:if test="${paginator.page == 0}">disabled</c:if>">
        <a class="page-link" href="<c:out value="${url_without_page_param}"/>">
          <span aria-hidden="true">&laquo;</span>
        </a>
      </li>
      <c:forEach begin="${paginator.page - 3 > 0 ? paginator.page - 3 : 0}" end="${paginator.page + 3 < paginator.lastPage ? paginator.page + 3 : paginator.lastPage}" var="i">
        <li class="page-item shadow-sm <c:if test="${paginator.page == i}">active</c:if>">
          <a class="page-link" href="<c:out value="${url_without_page_param}"/>${page_attr}=${i}"><c:out value="${i + 1}"/></a>
        </li>
      </c:forEach>
      <li class="page-item shadow-sm <c:if test="${paginator.page == paginator.lastPage}">disabled</c:if>">
        <a class="page-link" href="<c:out value="${url_without_page_param}"/>${page_attr}=${paginator.lastPage}">
          <span aria-hidden="true">&raquo;</span>
        </a>
      </li>
    </ul>
  </div>
</c:if>