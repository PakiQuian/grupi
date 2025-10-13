package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.db.Request;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.function.Function;

public class RequestDto {

    private Request.Status status;
    private int quantity;
    private Integer downPaymentDocumentId;
    private Integer finalPaymentDocumentId;
    private int userId;
    private int poolId;
    private Double total;

    private URI self;
    private URI user;
    private URI pool;

    public static Function<Request, RequestDto> mapper(UriInfo uriInfo) {
        return r -> fromRequest(uriInfo, r);
    }

    public static RequestDto fromRequest(UriInfo uriInfo, Request request) {
        final RequestDto dto = new RequestDto();

        dto.status = request.getStatus();
        dto.quantity = request.getQuantity();
        dto.downPaymentDocumentId = request.getDownPaymentDocumentId();
        dto.finalPaymentDocumentId = request.getFinalPaymentDocumentId();
        dto.userId = request.getUser().getId();
        dto.poolId = request.getPool().getId();
        dto.total = request.getTotal();

        // URIs
        dto.self = uriInfo.getBaseUriBuilder().path("api/requests").path(String.valueOf(request.getId())).build();
        dto.user = uriInfo.getBaseUriBuilder().path("api/users").path(String.valueOf(request.getUser().getId())).build();
        dto.pool = uriInfo.getBaseUriBuilder().path("api/pools").path(String.valueOf(request.getPool().getId())).build();

        return dto;
    }

    public Request.Status getStatus() {
        return status;
    }

    public void setStatus(Request.Status status) {
        this.status = status;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Integer getDownPaymentDocumentId() {
        return downPaymentDocumentId;
    }

    public void setDownPaymentDocumentId(Integer downPaymentDocumentId) {
        this.downPaymentDocumentId = downPaymentDocumentId;
    }

    public Integer getFinalPaymentDocumentId() {
        return finalPaymentDocumentId;
    }

    public void setFinalPaymentDocumentId(Integer finalPaymentDocumentId) {
        this.finalPaymentDocumentId = finalPaymentDocumentId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getPoolId() {
        return poolId;
    }

    public void setPoolId(int poolId) {
        this.poolId = poolId;
    }

    public Double getTotal() {
        return total;
    }

    public void setTotal(Double total) {
        this.total = total;
    }

    public URI getSelf() {
        return self;
    }

    public void setSelf(URI self) {
        this.self = self;
    }

    public URI getUser() {
        return user;
    }

    public void setUser(URI user) {
        this.user = user;
    }

    public URI getPool() {
        return pool;
    }

    public void setPool(URI pool) {
        this.pool = pool;
    }

}
