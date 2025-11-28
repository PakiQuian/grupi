package ar.edu.itba.paw.webapp.form.validations;

import ar.edu.itba.paw.webapp.form.UserRegisterForm;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class RegisterPasswordsMatchValidator implements ConstraintValidator<PasswordsMatch, UserRegisterForm> {

    @Override
    public boolean isValid(UserRegisterForm form, ConstraintValidatorContext context) {
        if (form == null || form.getPassword() == null || form.getPasswordConfirmation() == null)
            return false;
        return form.getPassword().equals(form.getPasswordConfirmation());
    }

}
