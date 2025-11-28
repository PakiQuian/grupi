package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.form.validations.PoolIdExists;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

public class RequestForm {

    @NotNull
    @PoolIdExists
    private Integer poolId;

    @NotNull
    @Min(value = 1)
    private Integer quantity;

    public int getPoolId() {
        return poolId;
    }

    public void setPoolId(final int poolId) {
        this.poolId = poolId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

}