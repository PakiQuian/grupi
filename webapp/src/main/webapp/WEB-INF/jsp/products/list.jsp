<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<!DOCTYPE html>
<html>
  <%@ include file="/templates/head.jsp" %>
  <body class="grey lighten-3">
    <%@ include file="/templates/navbar.jsp" %>
    <div class="container">
      <div class="row">
        <div class="col s3 left">
          <form action="/products" method="get">
            <div class="input-field">
              <input id="name" name="name" value="${param.name}" type="text" class="validate">
              <label for="name">Product name</label>

              <button class="btn waves-effect waves-light" type="submit">
                Submit<i class="material-icons right">search</i>
              </button>
            </div>
          </form>
        </div>

        <div class="col s3 right">
          <a href="/products/create" class="btn waves-effect waves-light">
            Create Product<i class="material-icons right">add</i>
          </a>
        </div>
      </div>

      <div class="row">
        <c:forEach items="${products}" var="product">
          <div class="col s12 m6 l4 xl3">
            <div class="card">
              <div class="card-content">
                <span class="card-title"><c:out value="${product.name}" /></span>
                <p><c:out value="${product.description}" /></p>
                <p>$<c:out value="${product.price}" /></p>
                <p><c:out value="${product.company.name}" /></p>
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
