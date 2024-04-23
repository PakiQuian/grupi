<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<%@ include file="/templates/head.jsp" %>
<body>
<div class="container">
    <div class="row justify-content-center">
        <div class="col-lg-10 col-md-12">
            <div class="card shadow">
                <div class="card-body">
                    <legend class="border-bottom fw-bold mb-4">Editar producto</legend>
                    <form method="post" enctype="multipart/form-data">
                        <fieldset>
                            <div class="row">
                                <div class="col-md-6 mb-3">
                                    <label for="name" class="form-label">Nombre del producto</label>
                                    <input value="<c:out value="${product.name}"></c:out>" type="text" class="form-control" id="name" name="name" required>
                                </div>
                            </div>
                            <div class="row">
                                <div class="col-md-6 mb-3">
                                    <label for="description" class="form-label">Descripcion del producto</label>
                                    <input value="<c:out value="${product.description}"></c:out>" type="text" class="form-control" id="description" name="description"
                                           required>
                                </div>
                                <div class="col-md-6 mb-3">
                                    <label for="price" class="form-label">Precio del producto</label>
                                    <input value="<c:out value="${product.price}"></c:out>" type="number" class="form-control" id="price" name="price" required>
                                </div>
                            </div>

                            <div class="mb-3">
                                <label for="image" class="form-label">Imagen del producto</label>
                                <input class="form-control" type="file" id="image" name="image">
                            </div>

                            <div class="mt-2">
                                <a href="${baseURL}products" class="btn btn-secondary">Cancelar</a>
                                <button class="btn btn-outline-success">Guardar</button>
                            </div>

                        </fieldset>
                    </form>
                </div>
            </div>
        </div>
    </div>
</div>
</body>
</html>