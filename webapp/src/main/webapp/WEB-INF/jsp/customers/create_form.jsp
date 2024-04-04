<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<html>
  <head>
    <link href="/css/style.css" rel="stylesheet" />
  </head>
  <body>
    <c:url value="/products/create" var="createUrl"/>

    <form action="${createUrl}" method="post">
      <div>
        <label>
          Email: <input type="email" name="email">
          Address: <input name="address">
        </label>
      </div>
      <div>
        <label>
          <button>Register!</button>
        </label>
      </div>
    </form>
  </body>
</html>
