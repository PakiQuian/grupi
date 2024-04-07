<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<%@ include file="/templates/head.jsp" %>
<body>
<div class="container">
    <div class="card shadow">
        <div class="card-body">
            <form method="post">
                <div class="mb-3">
                    <label for="company_name" class="form-label">Company name</label>
                    <input type="text" class="form-control" id="company_name" name="company_name" required>
                </div>
                <div class="mb-3">
                    <label for="name" class="form-label">Product name</label>
                    <input type="text" class="form-control" id="name" name="name" required>
                </div>
                <div class="mb-3">
                    <label for="description" class="form-label">Product description</label>
                    <input type="text" class="form-control" id="description" name="description" required>
                </div>
                <div class="mb-3">
                    <label for="price" class="form-label">Product price</label>
                    <input type="number" class="form-control" id="price" name="price" required>
                </div>
                <button type="submit" class="btn btn-primary">
                    Submit<i class="fa-solid fa-paper-plane ms-2"></i>
                </button>
            </form>
        </div>
    </div>
</div>

</body>
</html>