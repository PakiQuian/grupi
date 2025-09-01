package ar.edu.itba.paw.webapp.form.validations;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

// TODO: cambiar para jersey
@Documented
@Constraint(validatedBy = AllowedFiletypesValidator.class)
@Target({ElementType.METHOD, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface AllowedFiletypes {

    String message() default "File must be an image (jpeg, jpg, png)";

    String[] filetypes() default {"image/jpeg", "image/jpg", "image/png"};

    boolean optional() default false;

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

}
