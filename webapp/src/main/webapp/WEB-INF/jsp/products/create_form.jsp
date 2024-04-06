<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Create Product</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0-alpha1/dist/css/bootstrap.min.css" rel="stylesheet">
  <link href="/css/style.css" rel="stylesheet">
</head>
<body>
<%@ include file="/templates/navbar.jsp" %>
<c:url value="/products/create" var="createUrl"/>
<div class="container">
  <form action="${createUrl}" method="post">
    <div class="mb-3">
      <label for="name" class="form-label">Name</label>
      <input type="text" class="form-control" id="name" name="name">
    </div>
    <div class="mb-3">
      <label for="description" class="form-label">Description</label>
      <input type="text" class="form-control" id="description" name="description">
    </div>
    <div class="mb-3">
      <label for="price" class="form-label">Price</label>
      <input type="number" class="form-control" id="price" name="price">
    </div>
    <div class="mb-3">
      <label for="companyId" class="form-label">CompanyId (temporary)</label>
      <input type="text" class="form-control" id="companyId" name="companyId" value="${(companyId == null)? 1 : companyId}">
    </div>
    <button type="submit" class="btn btn-primary">Create Product</button>
  </form>
</div>

</body>
</html>
