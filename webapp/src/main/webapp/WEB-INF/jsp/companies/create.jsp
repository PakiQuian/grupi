<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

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
          <form:form modelAttribute="company_form" method="post">
            <fieldset>
              <div class="row">
                <div class="col-md-6 mb-3">
                  <form:label path="name" cssClass="form-label">Nombre</form:label>
                  <form:input path="name" type="text" cssClass="form-control" required="required" />
                  <form:errors path="name" cssClass="text-danger" element="p" />
                </div>
                <div class="col-md-6 mb-3">
                  <form:label path="address" cssClass="form-label">Direcci&oacute;n</form:label>
                  <form:input path="address" type="text" cssClass="form-control" required="required" />
                  <form:errors path="address" cssClass="text-danger" element="p" />
                </div>
              </div>
              <div class="row">
                <div class="col-md-6 mb-3">
                  <form:label path="email" cssClass="form-label">Direcci&oacute;n de correo</form:label>
                  <form:input path="email" type="email" cssClass="form-control" required="required" />
                  <form:errors path="email" cssClass="text-danger" element="p" />
                </div>
                <div class="col-md-6 mb-3">
                  <form:label path="phone" cssClass="form-label">N&uacute;mero de tel&eacute;fono</form:label>
                  <form:input path="phone" type="text" cssClass="form-control" placeholder="15-XXXX-XXXX" required="required" />
                  <form:errors path="phone" cssClass="text-danger" element="p" />
                </div>
              </div>

              <div class="mt-2">
                <button class="btn btn-outline-success">Crear</button>
              </div>
            </fieldset>
          </form:form>
        </div>
      </div>
    </div>
  </div>
</div>
</body>
</html>
