<%@page contentType="text/html;charset=UTF-8"%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>

<!DOCTYPE html>
<html>
    <%@ include file="/templates/head.jsp" %>
    <body>
        <div class="container">
            <%@ include file="/templates/messages.jsp" %>

            <div class="card shadow">
                <div class="card-header"><i class="fa fa-circle-info me-2"></i><spring:message code="general_information"/></div>
                <div class="card-body">
                    <div class="table-responsive">
                        <table class="table table-striped table-borderless mb-0">
                            <tbody>
                                <tr>
                                    <th scope="row" style="width: 50%"><spring:message code="name"/></th>
                                    <td><c:out value="${company.name}"/></td>
                                </tr>
                                <tr>
                                    <th scope="row"><spring:message code="address"/></th>
                                    <td><c:out value="${company.address}"/></td>
                                </tr>
                                <tr>
                                    <th scope="row"><spring:message code="email"/></th>
                                    <td><c:out value="${company.email}"/></td>
                                </tr>
                                <tr>
                                    <th scope="row"><spring:message code="phone"/></th>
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
