package ar.edu.itba.paw.webapp.form.validations;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = AllowedMimeTypesValidator.class)
@Target({ElementType.METHOD, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface AllowedMimeTypes {

    String message() default "Document must be of an allowed file type";

    String[] allowedTypes() default {};

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

}

