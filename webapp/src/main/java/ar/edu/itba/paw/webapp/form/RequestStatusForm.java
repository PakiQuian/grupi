package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.form.validations.ValidRequestStatus;

import javax.validation.constraints.NotNull;

public class RequestStatusForm {

    @NotNull
    @ValidRequestStatus
    private String status;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

}

