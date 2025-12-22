package ar.edu.itba.paw.webapp.form.validations;

import ar.edu.itba.paw.webapp.form.UserCreateForm;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class PasswordsMatchValidator implements ConstraintValidator<PasswordsMatch, UserCreateForm> {

    @Override
    public boolean isValid(UserCreateForm form, ConstraintValidatorContext context) {
        if (form == null || form.getPassword() == null || form.getPasswordConfirmation() == null)
            return false;
        return form.getPassword().equals(form.getPasswordConfirmation());
    }

}
