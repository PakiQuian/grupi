<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<!DOCTYPE html>
<html>
  <%@ include file="/templates/head.jsp" %>
  <body class="grey lighten-3">
    <%@ include file="/templates/navbar.jsp" %>
    <div class="container">
      <div class="row">
        <c:forEach items="${products}" var="product">
          <div class="col s12 m6 l4 xl3">
            <div class="card">
              <div class="card-content">
                <span class="card-title"><c:out value="${product.name}" /></span>
                <p><c:out value="${product.description}" /></p>
              </div>
              <div class="card-action">
                <a href="/products/${product.id}">View</a>
              </div>
            </div>
          </div>
        </c:forEach>
      </div>
    </div>
  </body>
</html>
