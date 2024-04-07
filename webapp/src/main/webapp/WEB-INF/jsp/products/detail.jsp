<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<%@ include file="/templates/head.jsp" %>
<body>
<c:url value="/requests/create-by-email" var="createRequestUrl"/>

<div class="container pb-5">
    <div class="card shadow">
        <div class="card-body">
            <div class="row justify-content-between mb-2">
                <div class="col">
                    <h5 class="card-title"><c:out value="${product.name}"/></h5>
                </div>
                <div class="col-2 text-end">
                    <c:url value="/" var="baseURL"/>
                    <a href="${baseURL}products/${product.id}/pools/create" class="btn btn-primary">Create Pool</a>
                </div>
            </div>
            <div class="row mb-2">
                <p class="card-text"><c:out value="${product.description}"/></p>
            </div>
            <div class="row mb-2">
                <p class="card-text">$<c:out value="${product.price}"/></p>
            </div>
            <div class="row mb-2">
                <p class="card-text"><c:out value="${product.company.name}"/></p>
            </div>
        </div>
    </div>

    <div class="row mt-4">
        <c:forEach var="pool" items="${pools}">
            <div class="col-4">
                <div class="card shadow">
                    <div class="card-body">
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

            <%--            <div class="col-4">--%>
            <%--                <div class="card shadow">--%>
            <%--                    <img src="https://http2.mlstatic.com/D_NQ_NP_654406-MLA52216239219_102022-O.webp"--%>
            <%--                         class="card-img-top" alt="Foto coca"/>--%>
            <%--                    <div class="card-body">--%>
            <%--                        <p class="card-text">--%>
            <%--                            <c:out value="Minimum amount for purchase: ${pool.minQuantity}"/>--%>
            <%--                        </p>--%>
            <%--                        <div class="progress">--%>
            <%--                            <div class="progress-bar" role="progressbar"--%>
            <%--                                 style="width: ${requests[pool.id] * 100 / pool.minQuantity}%;"--%>
            <%--                                 aria-valuenow="${requests[pool.id] * 100 / pool.minQuantity}" aria-valuemin="0"--%>
            <%--                                 aria-valuemax="100">--%>
            <%--                                    ${requests[pool.id] * 100 / pool.minQuantity}%--%>
            <%--                            </div>--%>
            <%--                        </div>--%>
            <%--                        <p>Cantidad actual: <span id="currentAmount1"><c:out value="${requests[pool.id]}"/></span></p>--%>

            <%--                        <form action="${createRequestUrl}" method="post">--%>
            <%--                            <div class="mb-3">--%>
            <%--                                <label for="quantity" class="form-label">Enter quantity</label>--%>
            <%--                                <input type="number" class="form-control" id="quantity" name="quantity" min="1"--%>
            <%--                                       value="1">--%>
            <%--                            </div>--%>
            <%--                            <div class="mb-3">--%>
            <%--                                <label for="customerEmail" class="form-label">Enter email</label>--%>
            <%--                                <input type="email" class="form-control" id="customerEmail"--%>
            <%--                                       name="customerEmail">--%>
            <%--                            </div>--%>
            <%--                            <input type="hidden" name="poolId" value="${pool.id}">--%>
            <%--                            <button type="submit" class="btn btn-primary">Make Request!</button>--%>
            <%--                        </form>--%>
            <%--                    </div>--%>
            <%--                </div>--%>
            <%--            </div>--%>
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
