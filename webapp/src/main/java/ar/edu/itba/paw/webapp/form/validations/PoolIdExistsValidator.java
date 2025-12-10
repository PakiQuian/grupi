package ar.edu.itba.paw.webapp.form.validations;

import ar.edu.itba.paw.interfaces.service.PoolService;
import org.springframework.beans.factory.annotation.Autowired;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class PoolIdExistsValidator implements ConstraintValidator<PoolIdExists, Integer> {

    @Autowired
    private PoolService poolService;

    @Override
    public void initialize(PoolIdExists constraintAnnotation) {
    }

    @Override
    public boolean isValid(Integer poolId, ConstraintValidatorContext constraintValidatorContext) {
        if (poolId == null)
            return false;
        return poolService.findById(poolId).isPresent();
    }

}
