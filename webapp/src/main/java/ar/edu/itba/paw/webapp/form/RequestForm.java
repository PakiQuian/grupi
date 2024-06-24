package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.Min;

public class RequestForm {

    @Min(1)
    private int quantity;

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

}
