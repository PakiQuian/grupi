package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.Min;

public class EditPoolForm {

    @Min(value = 1)
    private int minQuantity;

    private String nextURL;

    public int getMinQuantity() {
        return minQuantity;
    }

    public void setMinQuantity(final int minQuantity) {
        this.minQuantity = minQuantity;
    }

    public String getNextURL() {
        return nextURL;
    }

    public void setNextURL(final String nextURL) {
        this.nextURL = nextURL;
    }

}
