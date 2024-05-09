package ar.edu.itba.paw.webapp.form.validations;

import ar.edu.itba.paw.interfaces.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class ProductIdExistsValidator implements ConstraintValidator<ProductIdExists, Integer> {

    @Autowired
    private ProductService productService;

    @Override
    public void initialize(ProductIdExists constraintAnnotation) {
    }

    @Override
    public boolean isValid(Integer productId, ConstraintValidatorContext constraintValidatorContext) {
        if (productId == null)
            return false;
        return productService.findById(productId).isPresent();
    }

}
