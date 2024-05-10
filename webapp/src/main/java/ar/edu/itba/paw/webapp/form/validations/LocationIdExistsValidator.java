package ar.edu.itba.paw.webapp.form.validations;

import ar.edu.itba.paw.interfaces.service.LocationService;
import org.springframework.beans.factory.annotation.Autowired;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class LocationIdExistsValidator implements ConstraintValidator<LocationIdExists, Integer> {

    @Autowired
    private LocationService locationService;

    @Override
    public void initialize(LocationIdExists constraintAnnotation) {
    }

    @Override
    public boolean isValid(Integer locationId, ConstraintValidatorContext constraintValidatorContext) {
        if (locationId == null)
            return false;

        return locationService.findById(locationId).isPresent();
    }

}
