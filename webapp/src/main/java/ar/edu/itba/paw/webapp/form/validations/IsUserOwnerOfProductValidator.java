package ar.edu.itba.paw.webapp.form.validations;

import ar.edu.itba.paw.interfaces.service.ProductService;
import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.webapp.auth.AuthUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class IsUserOwnerOfProductValidator implements ConstraintValidator<IsUserOwnerOfProduct, Integer> {

    @Autowired
    private ProductService productService;

    @Autowired
    private UserService userService;

    @Override
    public void initialize(IsUserOwnerOfProduct constraintAnnotation) {
    }

    @Override
    public boolean isValid(Integer productId, ConstraintValidatorContext constraintValidatorContext) {
        if (productId == null)
            return false;
        AuthUser authUser = (AuthUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User user = userService.findById(authUser.getUserId()).orElse(null);
        return user != null && user.getCompany() != null
                && productService.findById(productId).map(product -> product.getCompany().getId() == user.getCompany().getId()).orElse(false);
    }

}
