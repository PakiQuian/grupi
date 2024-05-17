<%@ page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="row mb-4">
  <c:if test="${empty requestList}">
    <div class="col-12 text-center">
      <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;"
           alt="Empty list">
    </div>
  </c:if>
  <c:if test="${not empty requestList}">
    <div class="row mb-4">
      <c:set var="counter" value="${0}"/>
      <c:forEach items="${requestList}" var="request">
        <c:set var="total" value="${productPrice * request.quantity}"/>
        <c:set var="counter" value="${counter + 1}"/>
        <div class="col-md-6">
          <%@ include file="/templates/request_card.jsp" %>
        </div>
      </c:forEach>
    </div>
  </c:if>
</div>