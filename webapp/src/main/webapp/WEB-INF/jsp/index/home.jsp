<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>

<!DOCTYPE html>
<html>
    <%@ include file="/templates/head.jsp" %>
    <body>
        <div class="modal fade" id="notImplementedYet" tabindex="-1" aria-labelledby="createPoolModalLabel" aria-hidden="true">
            <div class="modal-dialog">
                <div class="modal-content">
                    <div class="modal-header">
                        <h1 class="modal-title fs-5" id="notImplementedYetLabel">Funcionalidad no dispnible</h1>
                        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                    </div>
                    <div class="modal-body">
                        <div class="alert alert-info text-center">
                            Esta funcionalidad todav&iacute;a no est&aacute; implementada<br>
                            Se estar&aacute; implementando en futuras iteraciones
                        </div>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cerrar</button>
                    </div>
                </div>
            </div>
        </div>

        <div class="container">
            <h2 class="text-center mb-5 mt-2">
                <span class="text-muted">Si quieres ir</span> <span class="fw-bold">r&aacute;pido</span>, <span class="text-muted">ve</span> <span class="fw-bold">solo</span><br>
                <span class="text-muted">Si quieres llegar</span> <span class="fw-bold">lejos</span>, <span class="text-muted">ve</span> <span class="fw-bold">acompa&ntilde;ado</span>
            </h2>


            <div class="row mb-4">
                <div class="col-2 d-flex flex-column align-items-center">
                    <form action="${baseURL}products">
                <input type="hidden" name="category" value="Comida">
                <button type="submit" class="btn">
                    <div class="card shadow rounded-circle text-center pt-3" style="width: 120px; cursor: pointer" >
                        <i class="fa-solid fa-bottle-water fa-3x"></i>
                        <p class="mt-2">Comida</p>
                    </div>
                </button>
            </form>
        </div>
                <div class="col-2 d-flex flex-column align-items-center">
            <form action="${baseURL}products">
                <input type="hidden" name="category" value="Bebidas">
                <button type="submit" class="btn">
                    <div class="card shadow rounded-circle text-center pt-3" style="width: 120px; cursor: pointer" >
                        <i class="fa-solid fa-bottle-water fa-3x"></i>
                        <p class="mt-2">Bebidas</p>
                    </div>
                </button>
            </form>
                </div>
                <div class="col-2 d-flex flex-column align-items-center">
                    <form action="${baseURL}products">
                <input type="hidden" name="category" value="Alcohol">
                <button type="submit" class="btn">
                    <div class="card shadow rounded-circle text-center pt-3" style="width: 120px; cursor: pointer" >
                        <i class="fa-solid fa-bottle-water fa-3x"></i>
                        <p class="mt-2">Alcohol</p>
                    </div>
                </button>
            </form>
        </div>
                <div class="col-2 d-flex flex-column align-items-center">
            <form action="${baseURL}products">
                <input type="hidden" name="category" value="Electro">
                <button type="submit" class="btn">
                    <div class="card shadow rounded-circle text-center pt-3" style="width: 120px; cursor: pointer" >
                        <i class="fa-solid fa-bottle-water fa-3x"></i>
                        <p class="mt-2">Electro</p>
                    </div>
                </button>
            </form>
        </div>
                <div class="col-2 d-flex flex-column align-items-center">
            <form action="${baseURL}products">
                <input type="hidden" name="category" value="Mascotas">
                <button type="submit" class="btn">
                    <div class="card shadow rounded-circle text-center pt-3" style="width: 120px; cursor: pointer" >
                        <i class="fa-solid fa-bottle-water fa-3x"></i>
                        <p class="mt-2">Mascotas</p>
                    </div>
                </button>
            </form>
        </div>
                <div class="col-2 d-flex flex-column align-items-center">
                    <form action="${baseURL}products">
                <input type="hidden" name="category" value="Higiene">
                <button type="submit" class="btn">
                    <div class="card shadow rounded-circle text-center pt-3" style="width: 120px; cursor: pointer" >
                        <i class="fa-solid fa-bottle-water fa-3x"></i>
                        <p class="mt-2">Higiene</p>
                    </div>
                </button>
            </form>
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
                    <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;" alt="Empty list">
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
