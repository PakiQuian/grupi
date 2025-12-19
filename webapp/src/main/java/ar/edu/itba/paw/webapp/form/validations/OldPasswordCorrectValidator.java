package ar.edu.itba.paw.webapp.form.validations;

import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.db.User;
import org.springframework.beans.factory.annotation.Autowired;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.Optional;

public class OldPasswordCorrectValidator implements ConstraintValidator<OldPasswordCorrect, String> {

    @Autowired
    private UserService userService;

    @Override
    public void initialize(OldPasswordCorrect constraintAnnotation) {
    }

    @Override
    public boolean isValid(String password, ConstraintValidatorContext context) {
        if (password == null || password.isEmpty())
            return true;
        final Optional<User> user = userService.getCurrentUser();
        return user.isPresent() && userService.checkPassword(user.get().getId(), password);
    }

}
