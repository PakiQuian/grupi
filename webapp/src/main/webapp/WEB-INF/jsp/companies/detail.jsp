<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
    <%@ include file="/templates/head.jsp" %>
    <body>
        <div class="container">
            <%@ include file="/templates/messages.jsp" %>

            <div class="card shadow">
                <div class="card-header"><i class="fa fa-circle-info me-2"></i>Informacion General</div>
                <div class="card-body">
                    <div class="table-responsive">
                        <table class="table table-striped table-borderless mb-0">
                            <tbody>
                                <tr>
                                    <th scope="row" style="width: 50%">Nombre</th>
                                    <td><c:out value="${company.name}"/></td>
                                </tr>
                                <tr>
                                    <th scope="row">Direccion</th>
                                    <td><c:out value="${company.address}"/></td>
                                </tr>
                                <tr>
                                    <th scope="row">Mail</th>
                                    <td><c:out value="${company.email}"/></td>
                                </tr>
                                <tr>
                                    <th scope="row">Numero de telefono</th>
                                    <td><c:out value="${company.phone}"/></td>
                                </tr>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>
    </body>
</html>