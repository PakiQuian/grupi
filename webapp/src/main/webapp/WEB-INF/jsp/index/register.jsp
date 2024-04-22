<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>

<!DOCTYPE html>
<html>
<%@ include file="/templates/head.jsp" %>
<body>
<form method="post">
  <div>
    <label for="email">Email: </label>
    <input type="email" id="email" name="email" required>
  </div>
  <div>
    <label for="password">Password: </label>
    <input type="password" id="password" name="password" required>
  </div>
  <div>
    <label for="repeat_password">Repeat password: </label>
    <input type="password" id="repeat_password" name="repeat_password" required>
  </div>
  <div>
    <button>Register</button>
  </div>
</form>
</body>
</html>
