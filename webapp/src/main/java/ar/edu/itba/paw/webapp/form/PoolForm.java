package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.Min;

public class PoolForm {

    //TODO: Add validations

    @Min(value = 0, message = "Product ID must exist")
    private int productId;

    @Min(value = 1, message = "Min quantity must be greater than zero")
    private int minQuantity;

    public int getProductId() {
        return productId;
    }

    public void setProduct(final int productId) {
        this.productId = productId;
    }

    public int getMinQuantity() {
        return minQuantity;
    }

    public void setMinQuantity(final int minQuantity) {
        this.minQuantity = minQuantity;
    }
}