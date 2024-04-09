<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>

<!DOCTYPE html>
<html>
<%@ include file="/templates/head.jsp" %>
<body>
<div class="container">
    <div class="row mb-4">
        <div class="col-2 d-flex flex-column align-items-center">
            <div class="card shadow rounded-circle text-center pt-3" style="width: 120px;">
                <i class="fa-solid fa-hamburger fa-3x"></i>
                <p class="mt-2">Comida</p>
            </div>
        </div>
        <div class="col-2 d-flex flex-column align-items-center">
            <div class="card shadow rounded-circle text-center pt-3" style="width: 120px;">
                <i class="fa-solid fa-bottle-water fa-3x"></i>
                <p class="mt-2">Bebidas</p>
            </div>
        </div>
        <div class="col-2 d-flex flex-column align-items-center">
            <div class="card shadow rounded-circle text-center pt-3" style="width: 120px;">
                <i class="fa-solid fa-wine-glass fa-3x"></i>
                <p class="mt-2">Alcohol</p>
            </div>
        </div>
        <div class="col-2 d-flex flex-column align-items-center">
            <div class="card shadow rounded-circle text-center pt-3" style="width: 120px;">
                <i class="fa-solid fa-tv fa-3x"></i>
                <p class="mt-2">Electro</p>
            </div>
        </div>
        <div class="col-2 d-flex flex-column align-items-center">
            <div class="card shadow rounded-circle text-center pt-3" style="width: 120px;">
                <i class="fa-solid fa-paw fa-3x"></i>
                <p class="mt-2">Mascotas</p>
            </div>
        </div>
        <div class="col-2 d-flex flex-column align-items-center">
            <div class="card shadow rounded-circle text-center pt-3" style="width: 120px;">
                <i class="fa-solid fa-soap fa-3x"></i>
                <p class="mt-2">Higiene</p>
            </div>
        </div>
    </div>
    <div class="card shadow mb-4">
        <div class="card-header"><i class="fa fa-users me-2"></i>Group by Sharing</div>
        <div class="card-body">
            <p class="card-text">
                Lorem ipsum dolor sit amet, officia excepteur ex fugiat reprehenderit enim labore culpa sint ad nisi
                Lorem pariatur
                mollit ex esse exercitation amet. Nisi anim cupidatat excepteur officia. Reprehenderit nostrud nostrud
                ipsum Lorem est
                aliquip amet voluptate voluptate dolor minim nulla est proident. Nostrud officia pariatur ut officia.
                Sit irure elit
                esse ea nulla sunt ex occaecat reprehenderit commodo officia dolor Lorem duis laboris cupidatat officia
                voluptate. Culpa
                proident adipisicing id nulla nisi laboris ex in Lorem sunt duis officia eiusmod. Aliqua reprehenderit
                commodo ex non
                excepteur duis sunt velit enim. Voluptate laboris sint cupidatat ullamco ut ea consectetur et est culpa
                et culpa duis.
                Images by <a href="https://storyset.com/people">People illustrations by Storyset</a>
            </p>
        </div>
    </div>
    <div class="col-lg-12">
        <div class="row" id="list">
            <c:if test="${empty pools}">
                <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;" alt="Empty list">
            </c:if>
            <c:forEach items="${pools}" var="pool">
                <div class="col-md-4 col-sm-6">
                    <div class="card shadow mb-3">
                        <div class="card-header">
                            <a class="text-decoration-none" href="${baseURL}products/${pool.product.id}">
                                <i class="fa fa-box-open me-2"></i>${pool.product.name}
                            </a>
                        </div>
                        <div class="card-body">
                            <div class="progress">
                                <c:set var="percentage" scope="session" value="${requestsCounts[pool.id] * 100 / pool.minQuantity}"/>
                                <div class="progress-bar
                                                <c:if test="${percentage < 15}">bg-danger</c:if>
                                                <c:if test="${percentage < 50}">bg-warning</c:if>
                                                <c:if test="${percentage >= 50}">bg-success</c:if>" role="progressbar" style="width: ${percentage}%;" aria-valuenow="${percentage}" aria-valuemin="0" aria-valuemax="100"></div>
                            </div>
                            <p class="text-center text-muted">${requestsCounts[pool.id]}/${pool.minQuantity}</p>

                            <form action="${baseURL}pools/${pool.id}/requests/create" method="post">
                                <div class="mb-3">
                                    <label for="quantity_${pool.id}" class="form-label">Enter quantity</label>
                                    <input type="number" class="form-control" id="quantity_${pool.id}" name="quantity" min="1" max="${pool.minQuantity - requestsCounts[pool.id]}" required/>
                                </div>
                                <div class="mb-3">
                                    <label for="email_${pool.id}" class="form-label">Enter your email</label>
                                    <input type="email" class="form-control" id="email_${pool.id}" name="email" required/>
                                </div>
                                <div class="d-grid mt-2">
                                    <button class="btn btn-primary">
                                        <i class="fa fa-right-to-bracket me-2"></i>Join
                                    </button>
                                </div>
                            </form>
                        </div>
                    </div>
                </div>
            </c:forEach>
        </div>
    </div>
</div>
</body>
</html>
