package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.db.Pool;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.Date;
import java.util.Objects;
import java.util.function.Function;

public class PoolDto {

    private int id;
    private int minQuantity;
    private Pool.Status status;
    private Date createdAt;
    private int downPayment;
    private double price;
    private int acceptedOrDeliveredRequestsSum;
    private int productsRequestedCount;
    private int pendingRequestsCount;
    private int pendingRequestsSum;
    private int acceptedRequestsCount;
    private int acceptedRequestsSum;
    private int rejectedRequestsCount;
    private int deliveredRequestsCount;
    private int deliveredRequestsSum;

    private URI selfUri;
    private URI productUri;
    private URI locationUri;
    private URI requestsUri;

    public static Function<Pool, PoolDto> mapper(UriInfo uriInfo) {
        return p -> fromPool(uriInfo, p);
    }

    public static PoolDto fromPool(UriInfo uriInfo, Pool pool) {
        final PoolDto dto = new PoolDto();

        dto.id = pool.getId();
        dto.minQuantity = pool.getMinQuantity();
        dto.status = pool.getStatus();
        dto.createdAt = pool.getCreatedAt();
        dto.downPayment = pool.getDownPayment();
        dto.price = pool.getPrice();
        dto.acceptedOrDeliveredRequestsSum = pool.getAcceptedOrDeliveredRequestsSum();
        dto.productsRequestedCount = pool.getProductsRequestedCount();
        dto.pendingRequestsCount = pool.getPendingRequestsCount();
        dto.pendingRequestsSum = pool.getPendingRequestsSum();
        dto.acceptedRequestsCount = pool.getAcceptedRequestsCount();
        dto.acceptedRequestsSum = pool.getAcceptedRequestsSum();
        dto.rejectedRequestsCount = pool.getRejectedRequestsCount();
        dto.deliveredRequestsCount = pool.getDeliveredRequestsCount();
        dto.deliveredRequestsSum = pool.getDeliveredRequestsSum();

        dto.selfUri = uriInfo.getBaseUriBuilder().path("api/pools").path(String.valueOf(pool.getId())).build();
        dto.productUri = uriInfo.getBaseUriBuilder().path("api/products").path(String.valueOf(pool.getProduct().getId())).build();
        dto.locationUri = uriInfo.getBaseUriBuilder().path("api/locations").path(String.valueOf(pool.getLocation().getId())).build();
        dto.requestsUri = uriInfo.getBaseUriBuilder().path("api/requests").queryParam("pool_id", String.valueOf(pool.getId())).build();

        return dto;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getMinQuantity() {
        return minQuantity;
    }

    public void setMinQuantity(int minQuantity) {
        this.minQuantity = minQuantity;
    }

    public Pool.Status getStatus() {
        return status;
    }

    public void setStatus(Pool.Status status) {
        this.status = status;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public int getDownPayment() {
        return downPayment;
    }

    public void setDownPayment(int downPayment) {
        this.downPayment = downPayment;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getAcceptedOrDeliveredRequestsSum() {
        return acceptedOrDeliveredRequestsSum;
    }

    public void setAcceptedOrDeliveredRequestsSum(int acceptedOrDeliveredRequestsSum) {
        this.acceptedOrDeliveredRequestsSum = acceptedOrDeliveredRequestsSum;
    }

    public int getProductsRequestedCount() {
        return productsRequestedCount;
    }

    public void setProductsRequestedCount(int productsRequestedCount) {
        this.productsRequestedCount = productsRequestedCount;
    }

    public int getPendingRequestsCount() {
        return pendingRequestsCount;
    }

    public void setPendingRequestsCount(int pendingRequestsCount) {
        this.pendingRequestsCount = pendingRequestsCount;
    }

    public int getPendingRequestsSum() {
        return pendingRequestsSum;
    }

    public void setPendingRequestsSum(int pendingRequestsSum) {
        this.pendingRequestsSum = pendingRequestsSum;
    }

    public int getAcceptedRequestsCount() {
        return acceptedRequestsCount;
    }

    public void setAcceptedRequestsCount(int acceptedRequestsCount) {
        this.acceptedRequestsCount = acceptedRequestsCount;
    }

    public int getAcceptedRequestsSum() {
        return acceptedRequestsSum;
    }

    public void setAcceptedRequestsSum(int acceptedRequestsSum) {
        this.acceptedRequestsSum = acceptedRequestsSum;
    }

    public int getRejectedRequestsCount() {
        return rejectedRequestsCount;
    }

    public void setRejectedRequestsCount(int rejectedRequestsCount) {
        this.rejectedRequestsCount = rejectedRequestsCount;
    }

    public int getDeliveredRequestsCount() {
        return deliveredRequestsCount;
    }

    public void setDeliveredRequestsCount(int deliveredRequestsCount) {
        this.deliveredRequestsCount = deliveredRequestsCount;
    }

    public int getDeliveredRequestsSum() {
        return deliveredRequestsSum;
    }

    public void setDeliveredRequestsSum(int deliveredRequestsSum) {
        this.deliveredRequestsSum = deliveredRequestsSum;
    }

    public URI getSelfUri() {
        return selfUri;
    }

    public void setSelfUri(URI selfUri) {
        this.selfUri = selfUri;
    }

    public URI getProductUri() {
        return productUri;
    }

    public void setProductUri(URI productUri) {
        this.productUri = productUri;
    }

    public URI getLocationUri() {
        return locationUri;
    }

    public void setLocationUri(URI locationUri) {
        this.locationUri = locationUri;
    }

    public URI getRequestsUri() {
        return requestsUri;
    }

    public void setRequestsUri(URI requestsUri) {
        this.requestsUri = requestsUri;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, minQuantity, status, createdAt, downPayment, price, acceptedOrDeliveredRequestsSum, productsRequestedCount, pendingRequestsCount, pendingRequestsSum, acceptedRequestsCount, acceptedRequestsSum, rejectedRequestsCount, deliveredRequestsCount, deliveredRequestsSum, selfUri, productUri, locationUri, requestsUri);
    }

}
