<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<html>
<head>
    <c:url value="/products/create" var="createProductUrl"/>
    <link href="/css/main.css" rel="stylesheet" />
</head>
<body>
<h2>Hello <c:out value="${company.name}" />!</h2>
<div>
    <form action="${createProductUrl}" method="get">
        <button type="submit" >Add new product</button>
    </form>
</div>
</body>
</html>
