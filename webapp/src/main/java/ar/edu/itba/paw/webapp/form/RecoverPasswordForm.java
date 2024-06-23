package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.form.validations.PasswordsMatch;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@PasswordsMatch
public class RecoverPasswordForm {

    @NotNull
    private String recoveryToken;

    @NotNull
    @Size(min = 1, max = 100)
    private String password;

    @NotNull
    @Size(min = 1, max = 100)
    private String passwordConfirmation;

    public String getRecoveryToken() {
        return recoveryToken;
    }

    public void setRecoveryToken(final String recoveryToken) {
        this.recoveryToken = recoveryToken;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(final String password) {
        this.password = password;
    }

    public String getPasswordConfirmation() {
        return passwordConfirmation;
    }

    public void setPasswordConfirmation(final String passwordConfirmation) {
        this.passwordConfirmation = passwordConfirmation;
    }

}
