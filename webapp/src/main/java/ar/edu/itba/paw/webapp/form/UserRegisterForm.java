package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.form.validations.EmailDoesNotExist;
import ar.edu.itba.paw.webapp.form.validations.LocationIdExists;
import ar.edu.itba.paw.webapp.form.validations.PasswordsMatch;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

@PasswordsMatch
public class UserRegisterForm {

    @NotNull
    @Email
    @EmailDoesNotExist
    @Size(min = 1, max = 30)
    private String email;

    @NotNull
    @Size(min = 1, max = 100)
    private String password;

    @NotNull
    @Size(min = 1, max = 100)
    private String passwordConfirmation;

    @NotNull
    @Size(min = 1, max = 30)
    private String firstName;

    @NotNull
    @Size(min = 1, max = 30)
    private String lastName;

    @LocationIdExists
    private int locationId;

    private boolean isCompany;

    @Pattern(regexp = "en|es")
    private String preferredLanguage;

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

    public int getLocationId() {
        return locationId;
    }

    public void setLocationId(final int locationId) {
        this.locationId = locationId;
    }

    public boolean getIsCompany() {
        return isCompany;
    }

    public void setIsCompany(boolean isCompany) {
        this.isCompany = isCompany;
    }

    public String getPreferredLanguage() {
        return preferredLanguage;
    }

    public void setPreferredLanguage(final String preferredLanguage) {
        this.preferredLanguage = preferredLanguage;
    }

}
