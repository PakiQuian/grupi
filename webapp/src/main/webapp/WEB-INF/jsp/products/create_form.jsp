<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<html>
<head>
  <link href="/css/style.css" rel="stylesheet" />
</head>
<body>
<c:url value="/product/create" var="createUrl"/>
<form action="${createUrl}" method="post">
  <div>
    <label>
      Name: <input type="name" name="name">
      Description: <input type="description" name="description">
      Price: <input type="price" name="price">
      CompanyId (temporary): <input type="companyId" name="companyId">
    </label>
  </div>
  <div>
    <label>
      <button>Create Product!</button>
    </label>
  </div>
</form>
</body>
</html>
