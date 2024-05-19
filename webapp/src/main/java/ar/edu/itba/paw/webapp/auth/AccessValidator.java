package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.interfaces.service.PoolService;
import ar.edu.itba.paw.interfaces.service.ProductService;
import ar.edu.itba.paw.interfaces.service.RequestService;
import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.db.Pool;
import ar.edu.itba.paw.models.db.Product;
import ar.edu.itba.paw.models.db.Request;
import ar.edu.itba.paw.models.db.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

@Component
public class AccessValidator {

    private final UserService userService;
    private final ProductService productService;
    private final PoolService poolService;
    private final RequestService requestService;

    @Autowired
    public AccessValidator(UserService userService, ProductService productService, PoolService poolService, RequestService requestService) {
        this.userService = userService;
        this.productService = productService;
        this.poolService = poolService;
        this.requestService = requestService;
    }

    public boolean isProductOwner(AuthUser user, String id) {
        final Optional<Product> product = productService.findById(Integer.parseInt(id));
        final Optional<User> loggedUser = userService.findById(user.getUserId());
        return product.isPresent() && loggedUser.isPresent() && product.get().getCompany().getId() == loggedUser.get().getCompany().getId();
    }

    public boolean isPoolOwner(AuthUser user, String id) {
        final Optional<Pool> pool = poolService.findById(Integer.parseInt(id));
        return pool.isPresent() && isProductOwner(user, String.valueOf(pool.get().getProduct().getId()));
    }

    public boolean isRequestOwner(AuthUser user, String id) {
        final Optional<Request> request = requestService.findById(Integer.parseInt(id));
        final Optional<User> loggedUser = userService.findById(user.getUserId());
        return request.isPresent() && loggedUser.isPresent() && request.get().getUser().getId() == loggedUser.get().getId();
    }

    //TODO: Check if this is correct
    public boolean isPoolDelivered(String id) {
//        final Optional<Pool> pool = poolService.findById(Integer.parseInt(id));
//        final HashMap<String, Object> conditions = new HashMap<>();
//        conditions.put("pool_id", Integer.parseInt(id));
//        conditions.put("re.status", Request.Status.DELIVERED.ordinal());
//        conditions.put("x.status", Pool.Status.FINISHED.ordinal());
//        final List<Request> requests = requestService.filter(conditions);
//        int sum = requests.stream().mapToInt(Request::getQuantity).sum();
//        return pool.isPresent() && pool.get().getStatus() != Pool.Status.CANCELLED && pool.get().getMinQuantity() <= sum;
        return true;
    }

    public boolean canEditPool(String id) {
        final Optional<Pool> pool = poolService.findById(Integer.parseInt(id));
        return pool.isPresent() && pool.get().getStatus() != Pool.Status.CANCELLED && pool.get().getStatus() != Pool.Status.FINISHED;
    }

    public boolean isRequestPoolOwner(AuthUser user, String id) {
        final Optional<Request> request = requestService.findById(Integer.parseInt(id));
        return request.isPresent() && isPoolOwner(user, String.valueOf(request.get().getPool().getId()));
    }

}
