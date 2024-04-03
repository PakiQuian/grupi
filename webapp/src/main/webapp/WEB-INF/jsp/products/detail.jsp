<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<!DOCTYPE html>
<html>
  <%@ include file="/templates/head.jsp" %>
  <body class="grey lighten-3">
    <%@ include file="/templates/navbar.jsp" %>
    <div class="container">
      <div class="card">
        <div class="card-content">
          <span class="card-title"><c:out value="${product.name}" /></span>
          <p><c:out value="${product.description}" /></p>
          <p>$<c:out value="${product.price}" /></p>
          <p><c:out value="${product.company.name}" /></p>
        </div>
      </div>
    </div>
  </body>
</html>
