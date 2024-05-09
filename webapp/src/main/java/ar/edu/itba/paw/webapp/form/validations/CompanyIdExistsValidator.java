package ar.edu.itba.paw.webapp.form.validations;

import ar.edu.itba.paw.interfaces.service.CompanyService;
import org.springframework.beans.factory.annotation.Autowired;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class CompanyIdExistsValidator implements ConstraintValidator<CompanyIdExists, Integer> {

    @Autowired
    private CompanyService companyService;

    @Override
    public void initialize(CompanyIdExists constraintAnnotation) {
    }

    @Override
    public boolean isValid(Integer companyId, ConstraintValidatorContext context) {
        if (companyId == null)
            return false;

        return companyService.findById(companyId).isPresent();
    }
}
