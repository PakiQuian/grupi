<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>

<!DOCTYPE html>
<html>
    <%@ include file="/templates/head.jsp" %>
    <body>
        <div class="container">
            <div class="row justify-content-center">
                <div class="col-lg-10 col-md-12">
                    <div class="card shadow">
                        <div class="card-body">
                            <legend class="border-bottom fw-bold mb-4">Crear empresa</legend>
                            <form method="post">
                                <fieldset>
                                    <div class="row">
                                        <div class="col-md-6 mb-3">
                                            <label for="name" class="form-label">Nombre</label>
                                            <input type="text" id="name" name="name" class="form-control" required>
                                        </div>
                                        <div class="col-md-6 mb-3">
                                            <label for="address" class="form-label">Direccion</label>
                                            <input type="text" id="address" name="address" class="form-control" required>
                                        </div>
                                    </div>
                                    <div class="row">
                                        <div class="col-md-6 mb-3">
                                            <label for="email" class="form-label">Mail</label>
                                            <input type="email" id="email" name="email" class="form-control" required>
                                        </div>
                                        <div class="col-md-6 mb-3">
                                            <label for="phone" class="form-label">Numero de telefono (Formato: 1511111111)</label>
                                            <input type="text" id="phone" name="phone" pattern="(15|11)[0-9]{8}" class="form-control" required>
                                        </div>
                                    </div>

                                    <div class="mt-2">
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
