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
                            <legend class="border-bottom fw-bold mb-4">Crear pool</legend>
                            <form method="post" enctype="multipart/form-data">
                                <fieldset>
                                    <div class="row">
                                        <div class="col-md-6 mb-3">
                                            <label for="product_id" class="form-label">Producto</label>
                                            <select name="product_id" id="product_id" class="form-control form-select" required>
                                                <option value="" selected>---------</option>
                                                <c:forEach items="${products}" var="product">
                                                    <option value="${product.id}" >
                                                        <c:out value="${product.name}" /> (<c:out value="${product.company.name}" />)
                                                    </option>
                                                </c:forEach>
                                            </select>
                                        </div>
                                        <div class="col-md-6 mb-3">
                                            <label for="min_quantity" class="form-label">Cantidad minima</label>
                                            <input type="number" class="form-control" id="min_quantity" name="min_quantity" required>
                                        </div>
                                    </div>

                                    <div class="mt-2">
                                        <a href="${baseURL}pools" class="btn btn-secondary">Cancelar</a>
                                        <button class="btn btn-outline-success">Crear</button>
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