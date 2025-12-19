package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.form.validations.ValidRequestStatus;

import javax.validation.constraints.AssertTrue;
import javax.validation.constraints.Min;

public class RequestPatchForm {

    @Min(value = 1)
    private Integer quantity;

    @ValidRequestStatus
    private String status;

    private String downPaymentUri;

    private String finalPaymentUri;

    @AssertTrue(message = "{atLeastOneField}")
    public boolean isAtLeastOneFieldPresent() {
        return quantity != null || status != null || downPaymentUri != null || finalPaymentUri != null;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDownPaymentUri() {
        return downPaymentUri;
    }

    public void setDownPaymentUri(String downPaymentUri) {
        this.downPaymentUri = downPaymentUri;
    }

    public String getFinalPaymentUri() {
        return finalPaymentUri;
    }

    public void setFinalPaymentUri(String finalPaymentUri) {
        this.finalPaymentUri = finalPaymentUri;
    }
}

