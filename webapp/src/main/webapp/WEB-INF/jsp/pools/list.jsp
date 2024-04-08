<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>

<!DOCTYPE html>
<%@ page contentType="text/html;charset=UTF-8"%>

<html lang="en" xmlns:th="http://www.thymeleaf.org">
<%@ include file="/templates/head.jsp" %>
<body>
<div class="container">
    <div class="row mb-4">
        <c:forEach items="${pools}" var="pool">
            <div class="col-4">
                <div class="card shadow">
                    <div class="card-body">
                        <p> <c:out value="${poolProduct[pool.id].name}"/></p>
                        <div class="progress">
                            <div class="progress-bar" role="progressbar"
                                 style="width: ${requestsCounts[pool.id] * 100 / pool.minQuantity}%;"
                                 aria-valuenow="${requestsCounts[pool.id] * 100 / pool.minQuantity}" aria-valuemin="0"
                                 aria-valuemax="100"></div>
                        </div>
                        <p>Minimum amount for purchase: <c:out value="${pool.minQuantity}"/></p>
                        <p>Current quantity: <c:out value="${requestsCounts[pool.id]}"/></p>

                        <c:url value="/pools/${pool.id}/requests/create" var="createRequestUrl"/>
                        <form id="poolForm_${pool.id}" action="${createRequestUrl}" method="post"
                              onsubmit="return validateForm(${pool.id});">
                            <div class="mb-3">
                                <label for="quantity_${pool.id}" class="form-label">Enter quantity</label>
                                <input type="number" class="form-control" id="quantity_${pool.id}" name="quantity"
                                       min="1">
                            </div>
                            <div class="mb-3">
                                <label for="email_${pool.id}" class="form-label">Enter your email</label>
                                <input type="email" class="form-control" id="email_${pool.id}" name="email">
                            </div>
                            <input type="hidden" name="poolId" value="${pool.id}">
                            <button type="submit" class="btn btn-primary" id="joinBtn_${pool.id}" disabled>Join</button>
                        </form>
                    </div>
                </div>
            </div>
        </c:forEach>
    </div>
</div>
</body>
<script>
    function validateForm(poolId) {
        var quantity = document.getElementById("quantity_" + poolId).value;
        var email = document.getElementById("email_" + poolId).value;
        if (quantity === "" || email === "") {
            alert("Please fill out both quantity and email fields.");
            return false;
        }
        return true;
    }

    document.querySelectorAll('form').forEach(function (form) {
        form.addEventListener('input', function () {
            var quantity = this.querySelector('input[name="quantity"]').value;
            var email = this.querySelector('input[name="email"]').value;
            var submitBtn = this.querySelector('button[type="submit"]');
            if (quantity !== "" && email !== "") {
                submitBtn.removeAttribute("disabled");
            } else {
                submitBtn.setAttribute("disabled", "disabled");
            }
        });
    });
</script>
</html>