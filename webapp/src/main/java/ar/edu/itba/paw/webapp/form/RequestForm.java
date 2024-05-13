package ar.edu.itba.paw.webapp.form;

import org.springframework.lang.Nullable;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

public class RequestForm {

    @NotNull
    @Min(1)
    private int quantity;

    @Nullable
    private String nextURL;

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    @Nullable
    public String getNextURL() {
        return nextURL;
    }

    public void setNextURL(@Nullable String nextURL) {
        this.nextURL = nextURL;
    }

}
