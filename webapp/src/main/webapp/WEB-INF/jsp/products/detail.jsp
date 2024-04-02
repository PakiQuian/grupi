<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<html>
<head>
    <link href="/css/main.css" rel="stylesheet" />
</head>
<body>
<h2> <c:out value="${product.name}" />!</h2>
<h3>Price:<c:out value="${product.price}" />!</h3>
<h4><c:out value="${product.description}" />!</h4>
</body>
</html>
