package ar.edu.itba.paw.webapp.form.validations;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = PoolIdExistsValidator.class)
@Target({ElementType.METHOD, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface PoolIdExists {

    String message() default "Pool does not exist";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

}
