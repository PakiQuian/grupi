<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<html>
<head>
  <link href="/css/style.css" rel="stylesheet" />
</head>
<body>
<c:url value="/company/create" var="createUrl"/>
<form action="${createUrl}" method="post">
  <div>
    <label>
      Name: <input type="name" name="name">
    </label>
  </div>
  <div>
    <label>
      <button>Create Company!</button>
    </label>
  </div>
</form>
</body>
</html>
