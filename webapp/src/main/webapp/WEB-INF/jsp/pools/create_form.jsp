<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<html>
<head>
  <link href="/css/style.css" rel="stylesheet" />
</head>
<body>
<c:url value="/pool/create" var="createUrl"/>
<form action="${createUrl}" method="post">
  <div>
    <label>
      MinQuantity: <input type="minQuantity" name="minQuantity">
      ProductId (temporary): <input type="productId" name="productId">
    </label>
  </div>
  <div>
    <label>
      <button>Create Pool!</button>
    </label>
  </div>
</form>
</body>
</html>
