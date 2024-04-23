package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.interfaces.ProductService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.Product;
import ar.edu.itba.paw.models.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class AccessValidator {

    @Autowired
    private UserService userService;

    @Autowired
    private ProductService productService;

    public boolean isProductOwner(AuthUser user, String id) {
        final Optional<Product> product = productService.findById(Long.parseLong(id));
        final Optional<User> loggedUser = userService.findById(user.getUserId());
        return product.isPresent() && loggedUser.isPresent() && product.get().getCompanyId() == loggedUser.get().getCompanyId();
    }

}
