package ar.edu.itba.paw.webapp.form.validations;

import ar.edu.itba.paw.interfaces.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class EmailDoesNotExistValidator implements ConstraintValidator<EmailDoesNotExist, String>{

    @Autowired
    private CustomerService customerService;

    @Override
    public void initialize(EmailDoesNotExist constraintAnnotation) {
    }

    @Override
    public boolean isValid(String email, ConstraintValidatorContext constraintValidatorContext) {
        if (email == null)
            return false;
        return customerService.findByEmail(email).isEmpty();
    }
}
