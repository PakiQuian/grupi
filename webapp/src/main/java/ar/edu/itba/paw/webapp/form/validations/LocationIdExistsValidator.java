package ar.edu.itba.paw.webapp.form.validations;

import ar.edu.itba.paw.interfaces.service.LocationService;
import ar.edu.itba.paw.models.db.Location;
import org.springframework.beans.factory.annotation.Autowired;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.Optional;

public class LocationIdExistsValidator implements ConstraintValidator<LocationIdExists, Integer> {

    @Autowired
    private LocationService locationService;

    @Override
    public void initialize(LocationIdExists constraintAnnotation) {
    }

    @Override
    public boolean isValid(Integer locationId, ConstraintValidatorContext constraintValidatorContext) {
        if (locationId == null || locationService == null)
            return false;

        Optional<Location> location = locationService.findById(locationId);
        return location.isPresent() && location.get().getId() != 1;
    }

}
