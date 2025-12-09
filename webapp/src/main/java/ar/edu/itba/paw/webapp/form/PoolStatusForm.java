package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.form.validations.ValidPoolStatus;

import javax.validation.constraints.NotNull;

public class PoolStatusForm {

    @NotNull
    @ValidPoolStatus
    private String status;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

}

