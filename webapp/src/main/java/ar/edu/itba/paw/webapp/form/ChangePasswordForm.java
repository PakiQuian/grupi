package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.form.validations.OldPasswordCorrect;

import javax.validation.constraints.Size;

public class ChangePasswordForm {

    @Size(min = 1, max = 100)
    @OldPasswordCorrect
    private String oldPassword;

    @Size(min = 1, max = 100)
    private String newPassword;

    public String getOldPassword() {
        return oldPassword;
    }

    public void setOldPassword(final String oldPassword) {
        this.oldPassword = oldPassword;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(final String newPassword) {
        this.newPassword = newPassword;
    }

}
