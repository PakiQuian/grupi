<%@page contentType="text/html;charset=UTF-8"%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<%@ include file="/templates/head.jsp" %>
<body>
<div class="container">
    <div class="row">
        <div class="d-flex flex-column align-items-center">
            <img src="${baseURL}media/500-error.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 500px;"
                 alt="Error 500">
        </div>
    </div>
</div>
</body>
</html>
