<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <c:url value="/products/" var="findProductUrl"/>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>SUCCESS</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0-alpha1/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="/css/main.css" rel="stylesheet">
</head>
<body>
<div class="container">
    <h2>Request ID: <c:out value="${request.id}" /></h2>
    <h3>Quantity: <c:out value="${request.quantity}" /></h3>
    <h3>CustomerId: <c:out value="${request.customerId}" /></h3>
    <h3>PoolId: <c:out value="${request.poolId}" /></h3>
    <h3>ProductId: <c:out value="${productId}" /></h3>
    <form action="${findProductUrl}${productId}" method="get">
    <button type="submit" >Click to go back to product</button>
    </form>
</div>


</body>
</html>
