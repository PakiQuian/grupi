package ar.edu.itba.paw.webapp.form.validations;

import ar.edu.itba.paw.interfaces.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class CategoryIdExistsValidator implements ConstraintValidator<CategoryIdExists, Integer> {

    @Autowired
    private CategoryService categoryService;

    @Override
    public void initialize(CategoryIdExists constraintAnnotation) {
    }

    @Override
    public boolean isValid(Integer categoryId, ConstraintValidatorContext context) {
        if (categoryId == null)
            return false;

        return categoryService.findById(categoryId).isPresent();
    }
}
