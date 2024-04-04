<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core_rt"%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Create Pool</title>
  <!-- Bootstrap CSS -->
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0-alpha1/dist/css/bootstrap.min.css" rel="stylesheet">
  <!-- Custom CSS -->
  <link href="/css/style.css" rel="stylesheet">
</head>
<body>
<c:url value="/pool/create" var="createUrl"/>
<div class="container">
  <form action="${createUrl}" method="post">
    <div class="mb-3">
      <label for="minQuantity" class="form-label">MinQuantity</label>
      <input type="text" class="form-control" id="minQuantity" name="minQuantity">
    </div>
    <div class="mb-3">
      <label for="productId" class="form-label">ProductId (temporary)</label>
      <input type="text" class="form-control" id="productId" name="productId">
    </div>
    <button type="submit" class="btn btn-primary">Create Pool</button>
  </form>
</div>

</body>
</html>
