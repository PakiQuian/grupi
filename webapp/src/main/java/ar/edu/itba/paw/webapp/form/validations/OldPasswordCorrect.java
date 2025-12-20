package ar.edu.itba.paw.webapp.form.validations;

import javax.validation.Constraint;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = OldPasswordCorrectValidator.class)
@Target({ElementType.METHOD, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface OldPasswordCorrect {

    String message() default "{OldPasswordCorrect}";

    Class<?>[] groups() default {};

    Class<?>[] payload() default {};

}
