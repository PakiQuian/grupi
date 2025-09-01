package ar.edu.itba.paw.webapp.form.validations;

import javax.validation.Constraint;
import java.lang.annotation.*;

// TODO: cambiar para jersey
@Documented
@Constraint(validatedBy = AllowedSizeValidator.class)
@Target({ElementType.METHOD, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface AllowedSize {

    String message() default "File size must be less than 10MB";

    Class<?>[] groups() default {};

    Class<?>[] payload() default {};

}
