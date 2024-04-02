<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<html>
<head>
    <link href="/css/main.css" rel="stylesheet" />
</head>
<body>
<h2>Hello <c:out value="${company.name}" />!</h2>
<div>
    <button onclick="window.location.href='/product/';">Add product!</button>
</div>
</body>
</html>
