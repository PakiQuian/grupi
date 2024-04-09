<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<%@ include file="/templates/head.jsp" %>


<!DOCTYPE html>
<html>
<body>
<div class="container">
    <div class="row">
        <div class="col-lg-4">
            <div class="card shadow mb-3">
                <div class="card-header"><i class="fa fa-bolt me-2"></i>Acciones</div>
                <div class="card-body">
                    <div class="d-grid">
                        <a class="text-decoration-none" href="${baseURL}products/${pool.product.id}">
                            <i class="fa fa-box-open me-2"></i>${pool.product.name}
                        </a>
                    </div>
                </div>
            </div>

            <div class="card shadow mb-3">
                <div class="card-header"><i class="fa fa-filter me-2"></i>Filtros</div>
                <div class="card-body">
                    <form action="#list">
                        <legend class="text-muted border-bottom">Por producto</legend>
                        <div class="mt-2">
                            <select name="product_id" id="product" class="form-control form-select">
                                <option value="" <c:if test="${param.product_id != null}">selected</c:if>>---------</option>
                                <c:forEach items="${products}" var="product">
                                    <option value="${product.id}" <c:if test="${param.product_id == product.id}">selected</c:if>>${product.name}</option>
                                </c:forEach>
                            </select>
                        </div>

                        <div class="d-grid">
                            <button class="btn btn-secondary mt-3">Buscar</button>
                            <c:if test="${param.product_id != null}">
                                <a href="${requestScope['javax.servlet.forward.request_uri']}" class="btn btn-secondary mt-2">Borrar busqueda</a>
                            </c:if>
                        </div>
                    </form>
                </div>
            </div>
        </div>

        <div class="col-lg-8">
            <div class="row row-cols-1 row-cols-md-2 row-cols-lg-3 g-4" id="list">
                <c:if test="${empty pools}">
                    <img src="${baseURL}media/empty.svg" class="rounded mx-auto d-block img-fluid" style="max-width: 400px;" alt="Empty list">
                </c:if>
                <c:forEach items="${pools}" var="pool">
                    <div class="col">

                        <c:set var="pool" value="${pool}" scope="request"/>
                        <c:set var="requestsCounts" value="${requestsCounts}" scope="request"/>

                        <jsp:include page="../components/poolcard.jsp" />
                    </div>
                </c:forEach>
            </div>
        </div>
    </div>
</div>
</body>
</html>
