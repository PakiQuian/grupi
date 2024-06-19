package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.form.validations.LocationIdExists;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

public class PoolFromProductForm {

    @LocationIdExists
    private int locationId;

    @Min(value = 1)
    private int minQuantity;

    @Min(value = 0)
    @Max(value = 100)
    private int downPayment;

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
