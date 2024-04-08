<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
    <%@ include file="/templates/head.jsp" %>
    <body>
        <div class="modal fade" id="createPoolModal" tabindex="-1" aria-labelledby="createPoolModalLabel" aria-hidden="true">
            <div class="modal-dialog">
                <div class="modal-content">
                    <form action="${baseURL}products/${product.id}/pools/create" method="post">
                        <div class="modal-header">
                            <h1 class="modal-title fs-5" id="createPoolModalLabel">Create pool</h1>
                            <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                        </div>
                        <div class="modal-body">
                            <fieldset>
                                <div class="mb-3">
                                    <label for="min_quantity" class="form-label">Minimum quantity</label>
                                    <input type="number" class="form-control" id="min_quantity" name="min_quantity" required>
                                </div>
                            </fieldset>
                        </div>
                        <div class="modal-footer">
                            <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Close</button>
                            <button class="btn btn-outline-success">Create</button>
                        </div>
                    </form>
                </div>
            </div>
        </div>

        <div class="container">
            <c:if test="${not empty messages}">
                <c:forEach var="message" items="${messages}">
                    <div class="shadow alert alert-${message.type} alert-dismissible fade show" role="alert">
                        <i class="fa-solid fa-circle-check"></i>
                            ${message.message}
                        <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                    </div>
                </c:forEach>
            </c:if>

            <div class="row">
                <div class="col-md-8">
                    <div class="card shadow">
                        <div class="card-header d-flex justify-content-between align-items-center">
                            <div>
                                <i class="fa fa-circle-info me-2"></i>General information
                            </div>
                            <div>
                                <button type="button" class="btn btn-sm btn-success" data-bs-toggle="modal" data-bs-target="#createPoolModal">
                                    <i class="fa fa-plus me-2"></i>Create Pool
                                </button>
                            </div>
                        </div>
                        <div class="card-body">
                            <div class="table-responsive">
                                <table class="table table-striped table-borderless mb-0">
                                    <tbody>
                                        <tr>
                                            <th scope="row" style="width: 50%">Name</th>
                                            <td><c:out value="${product.name}"/></td>
                                        </tr>
                                        <tr>
                                            <th scope="row">Description</th>
                                            <td><c:out value="${product.description}"/></td>
                                        </tr>
                                        <tr>
                                            <th scope="row">Price</th>
                                            <td>$<c:out value="${product.price}"/></td>
                                        </tr>
                                        <tr>
                                            <th scope="row">Company</th>
                                            <td>
                                                <a href="${baseURL}companies/${product.company.id}" class="text-decoration-none">
                                                    <c:out value="${product.company.name}"/>
                                                </a>
                                            </td>
                                        </tr>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>

                    <div class="row mt-4">
                        <c:forEach items="${pools}" var="pool">
                            <div class="col-lg-4 col-md-6">
                                <div class="card shadow mb-3">
                                    <div class="card-body">
                                        <div class="progress">
                                            <c:set var="percentage" scope="session" value="${requestsCounts[pool.id] * 100 / pool.minQuantity}"/>
                                            <div class="progress-bar <c:if test="${percentage < 15}">bg-danger</c:if> <c:if test="${percentage < 50}">bg-warning</c:if> <c:if test="${percentage >= 50}">bg-success</c:if>" role="progressbar" style="width: ${percentage}%;" aria-valuenow="${percentage}" aria-valuemin="0" aria-valuemax="100"></div>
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

                <div class="d-none d-md-block col-md-4">
                    <%-- TODO: agregar imagenes --%>
                    <img src="https://media.istockphoto.com/id/499208007/photo/coca-cola-classic-in-a-glass-bottle.jpg?s=612x612&w=0&k=20&c=hQ2ub4bQdSRjPkreJBMHT5lwZdXyyRd4dtf8w0NWVUg=" class="img-fluid rounded shadow" alt="...">
                </div>
            </div>
        </div>
    </body>
</html>
