<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
    <%@ include file="/templates/head.jsp" %>
    <body>
        <div class="container">
            <%@ include file="/templates/messages.jsp" %>

            <div class="row">
                <div class="col-lg-4">
                    <div class="card shadow mb-3">
                        <div class="card-header"><i class="fa fa-bolt me-2"></i>Acciones</div>
                        <div class="card-body">
                            <div class="d-grid">
                                <a class="btn btn-primary" href="${baseURL}products/create">Crear producto</a>
                            </div>
                        </div>
                    </div>

                    <div class="card shadow mb-3">
                        <div class="card-header"><i class="fa fa-filter me-2"></i>Filtros</div>
                        <div class="card-body">
                            <form action="#list">
                                <legend class="text-muted border-bottom">Nombre del producto</legend>
                                <input type="text" name="name" value="${param.name}" class="form-control" placeholder="Buscar...">

                                <div class="d-grid">
                                    <button class="btn btn-secondary mt-3">Buscar</button>
                                    <c:if test="${param.name != null}">
                                        <a href="${requestScope['javax.servlet.forward.request_uri']}" class="btn btn-secondary mt-2">Borrar busqueda</a>
                                    </c:if>
                                </div>
                            </form>
                        </div>
                    </div>
                </div>

                <div class="col-lg-8">
                    <c:if test="${empty products}">
                        <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;" alt="Empty list">
                    </c:if>
                    <div class="row" id="list">
                        <c:forEach items="${products}" var="product">
                            <div class="col-sm-6">
                                <div class="card shadow mb-3">
                                    <div class="card-header">
                                        <a href="${baseURL}companies/${product.companyId}" class="text-decoration-none">
                                            <i class="fa fa-building me-2"></i><c:out value="${product.company.name}"/>
                                        </a>
                                    </div>
                                    <div class="row g-0">
                                        <div class="col-md-4">
                                            <img src="${baseURL}images/${product.imageId}" class="card-img-top rounded-0" style="height: 135px; object-fit: cover" alt="...">
                                        </div>
                                        <div class="col-md-8">
                                            <div class="card-body">
                                                <h5 class="card-title">
                                                    <a href="${baseURL}products/${product.id}" class="text-decoration-none">
                                                        <c:out value="${product.name}"/>
                                                    </a>
                                                </h5>
                                                <p class="card-text"><c:out value="${product.description}"/></p>
                                                <p class="card-text">
                                                    <small class="text-muted">$<c:out value="${product.price}"/></small>
                                                </p>
<%--                                                <a href="${baseURL}products/${product.id}" class="btn btn-primary d-flex justify-content-center"><i class="fa fa-ellipsis"></i></a>--%>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                </div>
            </div>
        </div>
    </body>
</html>
