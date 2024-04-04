<nav class="deep-purple lighten-2">
  <c:url value="/" var="homeURL" />
  <c:url value="/products" var="productsURL" />
  <c:url value="/company" var="companyURL" />

  <div class="nav-wrapper container">
    <a href="${homeURL}" class="brand-logo"><i class="material-icons left">home</i>Inicio</a>
    <ul id="nav-mobile" class="right hide-on-med-and-down">
      <%-- <li>
        <form>
          <div class="input-field">
            <input id="search" type="search" required>
            <label class="label-icon" for="search"><i class="material-icons">search</i></label>
          </div>
        </form>
      </li> --%>
      <li><a href="${productsURL}">Productos</a></li>
      <li><a href="${companyURL}">&iquest;Sos una empresa?</a></li>
    </ul>
  </div>
</nav>
