package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.interfaces.service.PoolService;
import ar.edu.itba.paw.interfaces.service.ProductService;
import ar.edu.itba.paw.interfaces.service.RequestService;
import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.Pool;
import ar.edu.itba.paw.models.Product;
import ar.edu.itba.paw.models.Request;
import ar.edu.itba.paw.models.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class AccessValidator {

    private final UserService userService;
    private final ProductService productService;
    private final PoolService poolService;
    private final RequestService requestService;

    @Autowired
    public AccessValidator(final UserService userService, final ProductService productService, final PoolService poolService, final RequestService requestService) {
        this.userService = userService;
        this.productService = productService;
        this.poolService = poolService;
        this.requestService = requestService;
    }

    public boolean isProductOwner(AuthUser user, String id) {
        final Optional<Product> product = productService.findById(Integer.parseInt(id));
        final Optional<User> loggedUser = userService.findById(user.getUserId());
        return product.isPresent() && loggedUser.isPresent() && product.get().getCompanyId() == loggedUser.get().getCompanyId();
    }

    public boolean isPoolOwner(AuthUser user, String id) {
        final Optional<Pool> pool = poolService.findById(Integer.parseInt(id));
        return pool.isPresent() && isProductOwner(user, String.valueOf(pool.get().getProductId()));
    }

    public boolean isRequestOwner(AuthUser user, String id) {
        final Optional<Request> request = requestService.findById(Integer.parseInt(id));
        final Optional<User> loggedUser = userService.findById(user.getUserId());
        return request.isPresent() && loggedUser.isPresent() && request.get().getUserId() == loggedUser.get().getId();
    }

}
