<c:if test="${not empty messages}">
    <c:forEach var="message" items="${messages}">
        <div class="shadow alert alert-${message.type} alert-dismissible fade show" role="alert">
            <i class="fa-solid fa-${message.icon} me-2"></i>
            <spring:message code="${message.code}" />
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
        </div>
    </c:forEach>
</c:if>