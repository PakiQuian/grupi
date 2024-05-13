package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.form.validations.IsUserOwnerOfProduct;
import ar.edu.itba.paw.webapp.form.validations.LocationIdExists;
import ar.edu.itba.paw.webapp.form.validations.ProductIdExists;
import org.springframework.lang.Nullable;

import javax.validation.constraints.Min;

public class PoolForm {

    @ProductIdExists
    @IsUserOwnerOfProduct
    private int productId;

    @LocationIdExists
    private int locationId;

    @Min(value = 1)
    private int minQuantity;

    @Nullable
    private String nextURL;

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

    public int getLocationId() {
        return locationId;
    }

    public void setLocationId(final int locationId) {
        this.locationId = locationId;
    }

    public String getNextURL() {
        return nextURL;
    }

    public void setNextURL(final String nextURL) {
        this.nextURL = nextURL;
    }

}