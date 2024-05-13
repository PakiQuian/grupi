package ar.edu.itba.paw.webapp.form;

import org.springframework.lang.Nullable;

import javax.validation.constraints.Min;

public class EditPoolForm {

    @Min(value = 1)
    private int minQuantity;

    @Nullable
    private String nextURL;

    public int getMinQuantity() {
        return minQuantity;
    }

    public void setMinQuantity(final int minQuantity) {
        this.minQuantity = minQuantity;
    }

    @Nullable
    public String getNextURL() {
        return nextURL;
    }

    public void setNextURL(final String nextURL) {
        this.nextURL = nextURL;
    }

}
