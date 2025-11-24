package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.db.Pool;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.Date;
import java.util.function.Function;

public class PoolDto {

    private int id;
    private int minQuantity;
    private Pool.Status status;
    private Date createdAt;
    private int downPayment;
    private double price;
    private int productId;
    private int locationId;
    private int acceptedOrDeliveredRequestsSum;
    private int productsRequestedCount;
    private int pendingRequestsCount;
    private int pendingRequestsSum;
    private int acceptedRequestsCount;
    private int acceptedRequestsSum;
    private int rejectedRequestsCount;
    private int deliveredRequestsCount;
    private int deliveredRequestsSum;

    private URI self;
    private URI product;
    private URI location;
    private URI requests;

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
        dto.productId = pool.getProduct().getId();
        dto.locationId = pool.getLocation().getId();
        dto.acceptedOrDeliveredRequestsSum = pool.getAcceptedOrDeliveredRequestsSum();
        dto.productsRequestedCount = pool.getProductsRequestedCount();
        dto.pendingRequestsCount = pool.getPendingRequestsCount();
        dto.pendingRequestsSum = pool.getPendingRequestsSum();
        dto.acceptedRequestsCount = pool.getAcceptedRequestsCount();
        dto.acceptedRequestsSum = pool.getAcceptedRequestsSum();
        dto.rejectedRequestsCount = pool.getRejectedRequestsCount();
        dto.deliveredRequestsCount = pool.getDeliveredRequestsCount();
        dto.deliveredRequestsSum = pool.getDeliveredRequestsSum();

        // URIs
        dto.self = uriInfo.getBaseUriBuilder().path("api/pools").path(String.valueOf(pool.getId())).build();
        dto.product = uriInfo.getBaseUriBuilder().path("api/products").path(String.valueOf(pool.getProduct().getId())).build();
        dto.location = uriInfo.getBaseUriBuilder().path("api/locations").path(String.valueOf(pool.getLocation().getId())).build();
        dto.requests = uriInfo.getBaseUriBuilder().path("api/requests").queryParam("pool_id", String.valueOf(pool.getId())).build();

        return dto;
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

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public int getLocationId() {
        return locationId;
    }

    public void setLocationId(int locationId) {
        this.locationId = locationId;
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

    public URI getSelf() {
        return self;
    }

    public void setSelf(URI self) {
        this.self = self;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public URI getProduct() {
        return product;
    }

    public void setProduct(URI product) {
        this.product = product;
    }

    public URI getLocation() {
        return location;
    }

    public void setLocation(URI location) {
        this.location = location;
    }

    public URI getRequests() {
        return requests;
    }

    public void setRequests(URI requests) {
        this.requests = requests;
    }

}
