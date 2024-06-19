<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<c:if test="${paginator.lastPage > 0}">
  <div class="mt-4">
    <ul class="pagination justify-content-center">
      <li class="page-item shadow-sm <c:if test="${paginator.page == 0}">disabled</c:if>">
        <a class="page-link" href="<c:out value="${url_without_page_param}"/><c:if test="${tab_focus != null}">focus=<c:out value="${tab_focus}"/></c:if><c:if test="${focus != null}">#<c:out value="${focus}"/></c:if>">
          <span aria-hidden="true">&laquo;</span>
        </a>
      </li>
      <li class="page-item shadow-sm <c:if test="${paginator.page == 0}">disabled</c:if>">
        <a class="page-link" href="<c:out value="${url_without_page_param}"/>page=${paginator.page - 1}<c:if test="${tab_focus != null}">&focus=<c:out value="${tab_focus}"/></c:if><c:if test="${focus != null}">#<c:out value="${focus}"/></c:if>">
          <span aria-hidden="true">&lsaquo;</span>
        </a>
      </li>
      <c:if test="${paginator.page - 3 > 0}">
        <li class="page-item shadow-sm disabled">
          <a class="page-link" href="#"><span aria-hidden="true">...</span></a>
        </li>
      </c:if>
      <c:forEach begin="${paginator.page - 3 > 0 ? paginator.page - 3 : 0}" end="${paginator.page + 3 < paginator.lastPage ? paginator.page + 3 : paginator.lastPage}" var="i">
        <li class="page-item shadow-sm <c:if test="${paginator.page == i}">active</c:if>">
          <a class="page-link" href="<c:out value="${url_without_page_param}"/>page=${i}<c:if test="${tab_focus != null}">&focus=<c:out value="${tab_focus}"/></c:if><c:if test="${focus != null}">#<c:out value="${focus}"/></c:if>"><c:out value="${i + 1}"/></a>
        </li>
      </c:forEach>
      <c:if test="${paginator.page + 3 < paginator.lastPage}">
        <li class="page-item shadow-sm disabled">
          <a class="page-link" href="#"><span aria-hidden="true">...</span></a>
        </li>
      </c:if>
      <li class="page-item shadow-sm <c:if test="${paginator.page == paginator.lastPage}">disabled</c:if>">
        <a class="page-link" href="<c:out value="${url_without_page_param}"/>page=${paginator.page + 1}<c:if test="${tab_focus != null}">&focus=<c:out value="${tab_focus}"/></c:if><c:if test="${focus != null}">#<c:out value="${focus}"/></c:if>">
          <span aria-hidden="true">&rsaquo;</span>
        </a>
      </li>
      <li class="page-item shadow-sm <c:if test="${paginator.page == paginator.lastPage}">disabled</c:if>">
        <a class="page-link" href="<c:out value="${url_without_page_param}"/>page=${paginator.lastPage}<c:if test="${tab_focus != null}">&focus=<c:out value="${tab_focus}"/></c:if><c:if test="${focus != null}">#<c:out value="${focus}"/></c:if>">
          <span aria-hidden="true">&raquo;</span>
        </a>
      </li>
    </ul>
  </div>
</c:if>