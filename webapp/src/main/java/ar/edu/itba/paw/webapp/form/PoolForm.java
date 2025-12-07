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

    public Integer getProductId() {
        return productId;
    }

    public void setProductId(final Integer productId) {
        this.productId = productId;
    }

    public Integer getMinQuantity() {
        return minQuantity;
    }

    public void setMinQuantity(final Integer minQuantity) {
        this.minQuantity = minQuantity;
    }

    public Integer getDownPayment() {
        return downPayment;
    }

    public void setDownPayment(final Integer downPayment) {
        this.downPayment = downPayment;
    }

    public Integer getLocationId() {
        return locationId;
    }

    public void setLocationId(final Integer locationId) {
        this.locationId = locationId;
    }

}