package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.form.validations.OldPasswordCorrect;

import javax.validation.constraints.AssertTrue;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public class UserPatchForm {

    @Size(min = 1, max = 30)
    private String firstName;

    @Size(min = 1, max = 30)
    private String lastName;

    private String locationUri;

    @Size(min = 1, max = 100)
    @OldPasswordCorrect
    private String oldPassword;

    @Size(min = 8, max = 100)
    private String newPassword;

    @Pattern(regexp = "en|es")
    private String preferredLanguage;

    @AssertTrue(message = "{atLeastOneField}")
    public boolean isAtLeastOneFieldPresent() {
        return firstName != null || lastName != null || locationUri != null 
            || newPassword != null || preferredLanguage != null;
    }

    @AssertTrue(message = "{oldPasswordRequired}")
    public boolean isOldPasswordPresentIfNewPassword() {
        return newPassword == null || oldPassword != null;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getLocationUri() {
        return locationUri;
    }

    public void setLocationUri(String locationUri) {
        this.locationUri = locationUri;
    }

    public String getOldPassword() {
        return oldPassword;
    }

    public void setOldPassword(String oldPassword) {
        this.oldPassword = oldPassword;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }

    public String getPreferredLanguage() {
        return preferredLanguage;
    }

    public void setPreferredLanguage(String preferredLanguage) {
        this.preferredLanguage = preferredLanguage;
    }
}

