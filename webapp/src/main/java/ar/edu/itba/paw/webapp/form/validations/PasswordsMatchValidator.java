package ar.edu.itba.paw.webapp.form.validations;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.lang.reflect.Field;

public class PasswordsMatchValidator implements ConstraintValidator<PasswordsMatch, Object> {

    @Override
    public void initialize(PasswordsMatch constraintAnnotation) {
        ConstraintValidator.super.initialize(constraintAnnotation);
    }

    @Override
    public boolean isValid(Object o, ConstraintValidatorContext context) {
        try {
            Field passwordField = o.getClass().getDeclaredField("password");
            Field passwordConfirmationField = o.getClass().getDeclaredField("passwordConfirmation");

            passwordField.setAccessible(true);
            passwordConfirmationField.setAccessible(true);

            String password = (String) passwordField.get(o);
            String passwordConfirmation = (String) passwordConfirmationField.get(o);

            return password != null && password.equals(passwordConfirmation);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            return false;
        }
    }

}
