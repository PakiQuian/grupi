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
      <label><input type="checkbox" name="rememberme">Remember me on this device</label>
    </div>
    <div>
      <button>Login</button>
    </div>
  </form>
</body>
</html>
