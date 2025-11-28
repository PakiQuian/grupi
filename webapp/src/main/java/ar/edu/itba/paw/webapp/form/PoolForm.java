package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.form.validations.IsUserOwnerOfProduct;
import ar.edu.itba.paw.webapp.form.validations.LocationIdExists;
import ar.edu.itba.paw.webapp.form.validations.ProductIdExists;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

public class PoolForm {

    @NotNull
    @ProductIdExists
    @IsUserOwnerOfProduct
    private Integer productId;

    @NotNull
    @LocationIdExists
    private Integer locationId;

    @NotNull
    @Min(value = 1)
    private Integer minQuantity;

    @NotNull
    @Min(value = 0)
    @Max(value = 100)
    private Integer downPayment;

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

    public int getDownPayment() {
        return downPayment;
    }

    public void setDownPayment(final int downPayment) {
        this.downPayment = downPayment;
    }

    public int getLocationId() {
        return locationId;
    }

    public void setLocationId(final int locationId) {
        this.locationId = locationId;
    }

}