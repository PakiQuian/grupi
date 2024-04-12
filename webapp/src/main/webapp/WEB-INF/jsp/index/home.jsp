<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>

<!DOCTYPE html>
<html>
<%@ include file="/templates/head.jsp" %>
<body>
<div class="container">
    <h2 class="text-center mb-5 mt-2">
        <span class="text-muted">Si quieres ir</span> <span class="fw-bold">r&aacute;pido</span>, <span
            class="text-muted">ve</span> <span class="fw-bold">solo</span><br>
        <span class="text-muted">Si quieres llegar</span> <span class="fw-bold">lejos</span>, <span class="text-muted">ve</span>
        <span class="fw-bold">acompa&ntilde;ado</span>
    </h2>


    <div class="row mb-4">
        <div class="col-2 d-flex flex-column align-items-center">
            <a href="${baseURL}products?category_id=1">
                <button type="submit" class="btn">
                    <div class="card shadow rounded-4 text-center pt-3" style="width: 120px; cursor: pointer">
                        <i class="fa-solid fa-hamburger fa-3x"></i>
                        <p class="mt-2">Comida</p>
                    </div>
                </button>
            </a>
        </div>
        <div class="col-2 d-flex flex-column align-items-center">
            <a href="${baseURL}products?category_id=2">
                <button type="submit" class="btn">
                    <div class="card shadow rounded-4 text-center pt-3" style="width: 120px; cursor: pointer">
                        <i class="fa-solid fa-bottle-water fa-3x"></i>
                        <p class="mt-2">Bebidas</p>
                    </div>
                </button>
            </a>
        </div>
        <div class="col-2 d-flex flex-column align-items-center">
            <a href="${baseURL}products?category_id=3">
                <button type="submit" class="btn">
                    <div class="card shadow rounded-4 text-center pt-3" style="width: 120px; cursor: pointer">
                        <i class="fa-solid fa-wine-glass fa-3x"></i>
                        <p class="mt-2">Alcohol</p>
                    </div>
                </button>
            </a>
        </div>
        <div class="col-2 d-flex flex-column align-items-center">
            <a href="${baseURL}products?category_id=4">
                <button type="submit" class="btn">
                    <div class="card shadow rounded-4 text-center pt-3" style="width: 120px; cursor: pointer">
                        <i class="fa-solid fa-tv fa-3x"></i>
                        <p class="mt-2">Electro</p>
                    </div>
                </button>
            </a>
        </div>
        <div class="col-2 d-flex flex-column align-items-center">
            <a href="${baseURL}products?category_id=5">
                <button type="submit" class="btn">
                    <div class="card shadow rounded-4 text-center pt-3" style="width: 120px; cursor: pointer">
                        <i class="fa-solid fa-paw fa-3x"></i>
                        <p class="mt-2">Mascotas</p>
                    </div>
                </button>
            </a>
        </div>
        <div class="col-2 d-flex flex-column align-items-center">
            <a href="${baseURL}products?category_id=6">
                <button type="submit" class="btn">
                    <div class="card shadow rounded-4 text-center pt-3" style="width: 120px; cursor: pointer">
                        <i class="fa-solid fa-soap fa-3x"></i>
                        <p class="mt-2">Higiene</p>
                    </div>
                </button>
            </a>
        </div>
    </div>

    <%-- <div class="card shadow mb-4">
        <div class="card-header"><i class="fa fa-users me-2"></i>Ahorar</div>
        <div class="card-body">
            <p class="card-text">
            </p>
        </div>
    </div> --%>

    <div class="row mt-4">
        <c:if test="${empty pools}">
            <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;"
                 alt="Empty list">
        </c:if>
        <c:forEach items="${pools}" var="pool">
            <div class="col-lg-3 col-md-4 col-sm-6">
                <%@ include file="/templates/poolcard.jsp" %>
            </div>
        </c:forEach>
    </div>

    <div class="text-center mt-4">
        <small class="text-muted">Im&aacute;genes provistas por <a href="https://storyset.com">Storyset</a></small>
    </div>
</div>
</body>
</html>
