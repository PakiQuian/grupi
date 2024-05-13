package ar.edu.itba.paw.webapp.form.validations;

import javax.validation.Constraint;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = IsUserOwnerOfProductValidator.class)
@Target({ElementType.METHOD, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface IsUserOwnerOfProduct {

    String message() default "The company is not the owner of the product";

    Class<?>[] groups() default {};

    Class<?>[] payload() default {};

}
