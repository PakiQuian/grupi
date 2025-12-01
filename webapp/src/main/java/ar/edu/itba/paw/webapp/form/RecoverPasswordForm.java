package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.form.validations.OldPasswordCorrect;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class RecoverPasswordForm {

    @NotNull
    @Size(min = 1, max = 100)
    @OldPasswordCorrect
    private String password;

    public String getPassword() {
        return password;
    }

    public void setPassword(final String password) {
        this.password = password;
    }

}
