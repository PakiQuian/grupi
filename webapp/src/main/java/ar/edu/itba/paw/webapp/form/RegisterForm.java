package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.form.validations.EmailDoesNotExist;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotNull;

public class RegisterForm {

    @Email
    @EmailDoesNotExist
    private String email;

    @NotNull
    private String password;

    @NotNull
    private String passwordConfirmation;

    public String getEmail() {
        return email;
    }

    public void setEmail(final String email) {
        this.email = email;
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
