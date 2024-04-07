<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<!DOCTYPE html>

<html lang="es">
<%@ include file="/templates/head.jsp" %>
<body>
<div class="container mt-5">
    <div class="card shadow">
        <div class="card-header">
            <h1 class="text-center">Create Company</h1>
        </div>
        <div class="card-body">
            <c:url value="/companies/create" var="createCompanyUrl"/>

            <form action="${createCompanyUrl}" method="post">
                <div class="form-floating mb-3">
                    <input type="text" class="form-control" id="name" name="name" placeholder="CompanyName">
                    <label for="name">Name</label>
                </div>
                <div class="form-floating mb-3">
                    <input type="email" class="form-control" id="email" name="email" placeholder="name@example.com">
                    <label for="email">Email</label>
                </div>
                <div>
                    <button type="submit" class="btn btn-primary"><i class="fa-solid fa-circle-plus me-2"></i>Create
                    </button>
                </div>
            </form>
        </div>

    </div>
</div>
</body>
</html>
