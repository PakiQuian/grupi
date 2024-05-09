package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.form.validations.EmailDoesNotExist;
import ar.edu.itba.paw.webapp.form.validations.LocationIdExists;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class UserRegisterForm {

    @Email
    @EmailDoesNotExist
    private String email;

    @NotNull
    private String password;

    @NotNull
    private String passwordConfirmation;

    @LocationIdExists
    private int locationId;

    @Size(min = 1, max = 30)
    @NotNull
    private String firstName;

    @Size(min = 1, max = 30)
    @NotNull
    private String lastName;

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

    public int getLocationId() {
        return locationId;
    }

    public void setLocationId(final int locationId) {
        this.locationId = locationId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(final String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(final String lastName) {
        this.lastName = lastName;
    }

}
