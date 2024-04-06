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
<c:url value="/requests/create" var="createUrl"/>
<div class="container">
  <form action="${createUrl}" method="post">
    <div class="mb-3">
      <label for="quantity" class="form-label">Quantity</label>
      <input type="text" class="form-control" id="quantity" name="quantity">
    </div>
    <div class="mb-3">
      <label for="customerId" class="form-label">customerId (temporary)</label>
      <input type="number" class="form-control" id="customerId" name="customerId">
    </div>
    <div class="mb-3">
      <label for="poolId" class="form-label">PoolId (temporary)</label>
      <input type="text" class="form-control" id="poolId" name="poolId">
    </div>
    <button type="submit" class="btn btn-primary">Make Request</button>
  </form>
</div>

</body>
</html>
