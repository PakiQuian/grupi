<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<html>
<head>
    <link href="/css/main.css" rel="stylesheet" />
</head>
<body>
<h2> <c:out value="${pool.id}" />!</h2>
<h3>Minimum Quantity:<c:out value="${pool.minQuantity}" />!</h3>
</body>
</html>
