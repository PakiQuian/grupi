<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<!DOCTYPE html>
<html>
  <%@ include file="/templates/head.jsp" %>
  <body class="grey lighten-3">
    <%@ include file="/templates/navbar.jsp" %>
    <div class="container">
      <div class="card">
        <div class="card-content">
          <c:url value="/products/create" var="createProductUrl" />

          <form action="${createProductUrl}" method="post">
            <div class="input-field">
              <input id="company_name" name="company_name" type="text" class="validate" required>
              <label for="company_name">Company name</label>
            </div>
            <div class="input-field">
              <input id="name" name="name" type="text" class="validate" required>
              <label for="name">Product name</label>
            </div>
            <div class="input-field">
              <input id="description" name="description" type="text" class="validate" required>
              <label for="description">Product description</label>
            </div>
            <div class="input-field">
              <input id="price" name="price" type="number" class="validate" required>
              <label for="price">Product price</label>
            </div>

            <button class="btn waves-effect waves-light" type="submit">
              Submit<i class="material-icons right">send</i>
            </button>
          </form>
        </div>
      </div>
    </div>
  </body>
</html>
