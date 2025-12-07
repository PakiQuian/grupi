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

    public Integer getPoolId() {
        return poolId;
    }

    public void setPoolId(final Integer poolId) {
        this.poolId = poolId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

}