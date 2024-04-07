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
                    <label for="min_quantity" class="form-label">Minimum Quantity</label>
                    <input type="number" class="form-control" id="min_quantity" name="min_quantity" required>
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