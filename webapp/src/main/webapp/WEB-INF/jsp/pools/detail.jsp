<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <c:url value="/request" var="createRequestUrl"/>

    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Pool Details</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0-alpha1/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="/css/main.css" rel="stylesheet">
</head>
<body>
<div class="container">
    <h2>Pool ID: <c:out value="${pool.id}" /></h2>
    <h3>Minimum Quantity: <c:out value="${pool.minQuantity}" /></h3>
    <c:set var="totalQuantity" value="0" />

    <c:forEach var="request" items="${requests}">
        <c:set var="totalQuantity" value="${totalQuantity + request.quantity}" />
    </c:forEach>
    <h3>Current Quantity: <c:out value="${totalQuantity}" /></h3>
</div>
<div>
    <form action="${createRequestUrl}" method="get">
        <button type="submit" >Make request</button>
    </form>
</div>

</body>
</html>
