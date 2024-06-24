package ar.edu.itba.paw.webapp.form.validations;

import ar.edu.itba.paw.webapp.form.RecoverPasswordForm;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class RecoverPasswordsMatchValidator implements ConstraintValidator<PasswordsMatch, RecoverPasswordForm> {

    @Override
    public boolean isValid(RecoverPasswordForm form, ConstraintValidatorContext context) {
        return form.getPassword().equals(form.getPasswordConfirmation());
    }

}
