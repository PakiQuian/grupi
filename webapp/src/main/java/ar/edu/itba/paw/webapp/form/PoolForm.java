package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.form.validations.ProductIdExists;

import javax.validation.constraints.Min;

public class PoolForm {

    @ProductIdExists
    private int productId;

    @Min(value = 1)
    private int minQuantity;

    public int getProductId() {
        return productId;
    }

    public void setProductId(final int productId) {
        this.productId = productId;
    }

    public int getMinQuantity() {
        return minQuantity;
    }

    public void setMinQuantity(final int minQuantity) {
        this.minQuantity = minQuantity;
    }

}