<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<%@ include file="/templates/head.jsp" %>
<body>
<div class="container">
    <!-- TODO: arreglar para error 403 (access denied) -->
    <div class="row">
        <div class="d-flex flex-column align-items-center">
            <img src="${baseURL}media/404-error.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 500px;"
                 alt="Error 404">
        </div>
    </div>
</div>
</body>
</html>