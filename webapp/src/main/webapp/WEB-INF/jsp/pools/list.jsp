<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>

<!DOCTYPE html>

<html>
    <%@ include file="/templates/head.jsp" %>
    <body>
    <div class="container">
        <div class="row">
            <div class="col-lg-4">
                <div class="card shadow mb-3">
                    <div class="card-header"><i class="fa fa-bolt me-2"></i>Actions</div>
                    <div class="card-body">
                        <div class="d-grid">
                            <a class="btn btn-primary" href="${baseURL}pools/create">Create pool</a>
                        </div>
                    </div>
                </div>

                <div class="card shadow mb-3">
                    <div class="card-header"><i class="fa fa-filter me-2"></i>Filters</div>
                    <div class="card-body">
                        <form action="#list">
                            <legend class="text-muted border-bottom">By product</legend>
                            <div class="mt-2">
                                <select name="product_id" id="product" class="form-control form-select">
                                    <option value="" <c:if test="${param.product_id != null}">selected</c:if>>---------</option>
                                    <c:forEach items="${products}" var="product">
                                        <option value="${product.id}" <c:if test="${param.product_id == product.id}">selected</c:if>>${product.name}</option>
                                    </c:forEach>
                                </select>
                            </div>

                            <div class="d-grid">
                                <button class="btn btn-secondary mt-3">Search</button>
                                <c:if test="${param.product_id != null}">
                                    <a href="${requestScope['javax.servlet.forward.request_uri']}" class="btn btn-secondary mt-2">Clear search</a>
                                </c:if>
                            </div>
                        </form>
                    </div>
                </div>
            </div>

            <div class="col-lg-8">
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
    </div>
    </body>
</html>