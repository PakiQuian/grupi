package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.interfaces.service.*;
import ar.edu.itba.paw.models.db.*;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.models.querybuilder.QueryCondition;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Component
public class AccessValidator {

    private final UserService userService;
    private final ProductService productService;
    private final PoolService poolService;
    private final RequestService requestService;
    private final ReviewService reviewService;

    @Autowired
    public AccessValidator(
            final UserService userService,
            final ProductService productService,
            final PoolService poolService,
            final RequestService requestService,
            final ReviewService reviewService
    ) {
        this.userService = userService;
        this.productService = productService;
        this.poolService = poolService;
        this.requestService = requestService;
        this.reviewService = reviewService;
    }

    public boolean isUserSelf(final AuthUser authUser, final String id) {
        return authUser.getUserId() == Integer.parseInt(id);
    }

    public boolean isCompanyOwner(final AuthUser authUser, final String id) {
        final Optional<User> user = userService.findById(Integer.parseInt(id));
        return user.isPresent() && user.get().getCompany() != null && user.get().getCompany().getOwner().getId() == authUser.getUserId();
    }

    public boolean canBlockUser(final String id) {
        final Optional<User> user = userService.findById(Integer.parseInt(id));
        return user.isPresent() && user.get().getCompany() == null && !user.get().isAdmin() && user.get().getBlockLevel() >= 0 && user.get().getBlockLevel() <= 4;
    }

    public boolean isProductOwner(final AuthUser authUser, final String id) {
        final Optional<Product> product = productService.findById(Integer.parseInt(id));
        final Optional<User> user = userService.findById(authUser.getUserId());
        return product.isPresent() && user.isPresent() && product.get().getCompany().getId() == user.get().getCompany().getId();
    }

    public boolean canDeleteProduct(final String id) {
        return productService.canDelete(Integer.parseInt(id));
    }

    public boolean isPoolOwner(final AuthUser authUser, final String id) {
        final Optional<Pool> pool = poolService.findById(Integer.parseInt(id));
        return pool.isPresent() && isProductOwner(authUser, String.valueOf(pool.get().getProduct().getId()));
    }

    public boolean isRequestOwner(final AuthUser authUser, final String id) {
        final Optional<Request> request = requestService.findById(Integer.parseInt(id));
        final Optional<User> user = userService.findById(authUser.getUserId());
        return request.isPresent() && user.isPresent() && request.get().getUser().getId() == user.get().getId();
    }

    public boolean isRequestPoolOwner(final AuthUser authUser, final String id) {
        final Optional<Request> request = requestService.findById(Integer.parseInt(id));
        return request.isPresent() && isPoolOwner(authUser, String.valueOf(request.get().getPool().getId()));
    }

    public boolean isReviewOwner(final AuthUser authUser, final String id) {
        final Optional<Review> review = reviewService.findById(Integer.parseInt(id));
        final Optional<User> user = userService.findById(authUser.getUserId());
        return review.isPresent() && user.isPresent() && (
                review.get().getReviewer().getId() == authUser.getUserId() ||
                        review.get().getProduct().getCompany().getId() == user.get().getCompany().getId()
        );
    }

    public boolean canCreatePool(final AuthUser authUser) {
        final Optional<User> user = userService.findById(authUser.getUserId());
        return user.isPresent() && user.get().getCompany() != null && !user.get().getCompany().getCbu().isEmpty();
    }

    public boolean canEditPool(final String id) {
        final Optional<Pool> pool = poolService.findById(Integer.parseInt(id));
        return pool.isPresent() && List.of(Pool.Status.AVAILABLE, Pool.Status.PAUSED).contains(pool.get().getStatus());
    }

    public boolean canAwaitPool(final String id) {
        final Optional<Pool> pool = poolService.findById(Integer.parseInt(id));
        if (pool.isEmpty())
            return false;
        if (pool.get().getStatus() == Pool.Status.DELIVERING && pool.get().getDeliveredRequestsCount() == 0)
            return true;
        return List.of(Pool.Status.AVAILABLE, Pool.Status.PAUSED).contains(pool.get().getStatus());
    }

    public boolean canPausePool(final String id) {
        final Optional<Pool> pool = poolService.findById(Integer.parseInt(id));
        return pool.isPresent() && pool.get().getStatus() == Pool.Status.AVAILABLE;
    }

    public boolean canCancelPool(final String id) {
        final Optional<Pool> pool = poolService.findById(Integer.parseInt(id));
        return pool.isPresent() && List.of(Pool.Status.AVAILABLE, Pool.Status.PAUSED).contains(pool.get().getStatus()) &&
                pool.get().getAcceptedRequestsCount() == 0 && pool.get().getDeliveredRequestsCount() == 0;
    }

    public boolean canDeliverPool(final String id) {
        final Optional<Pool> pool = poolService.findById(Integer.parseInt(id));
        return pool.isPresent() &&
                List.of(Pool.Status.AVAILABLE, Pool.Status.PAUSED).contains(pool.get().getStatus()) &&
                pool.get().getAcceptedRequestsSum() >= pool.get().getMinQuantity();
    }

    public boolean canFinishPool(final String id) {
        final Optional<Pool> pool = poolService.findById(Integer.parseInt(id));
        return pool.isPresent() && pool.get().getStatus() == Pool.Status.DELIVERING && pool.get().getAcceptedRequestsCount() == 0;
    }

    public boolean canChangePoolStatus(final String id, final String statusStr) {
        if (statusStr == null || statusStr.isEmpty()) {
            return false;
        }

        final Pool.Status newStatus;
        try {
            newStatus = Pool.Status.valueOf(statusStr);
        } catch (IllegalArgumentException e) {
            return false;
        }

        return switch (newStatus) {
            case AVAILABLE -> canAwaitPool(id);
            case PAUSED -> canPausePool(id);
            case CANCELLED -> canCancelPool(id);
            case DELIVERING -> canDeliverPool(id);
            case FINISHED -> canFinishPool(id);
        };
    }

    public boolean canCreateRequest(final String id) {
        final Optional<Pool> pool = poolService.findById(Integer.parseInt(id));
        return pool.isPresent() && pool.get().getStatus() == Pool.Status.AVAILABLE;
    }

    public boolean canEditRequest(final String id) {
        final Optional<Request> request = requestService.findById(Integer.parseInt(id));
        return request.isPresent() &&
                List.of(Pool.Status.AVAILABLE, Pool.Status.PAUSED).contains(request.get().getPool().getStatus()) &&
                request.get().getStatus() == Request.Status.PENDING &&
                request.get().getDownPaymentDocumentId() == null;
    }

    public boolean canDeleteRequest(final AuthUser authUser, final String id) {
        final Optional<Request> request = requestService.findById(Integer.parseInt(id));
        return request.isPresent() && request.get().getUser().getId() == authUser.getUserId() &&
                List.of(Pool.Status.AVAILABLE, Pool.Status.PAUSED).contains(request.get().getPool().getStatus()) &&
                request.get().getStatus() == Request.Status.PENDING;
    }

    public boolean canAwaitRequest(final String id) {
        final Optional<Request> request = requestService.findById(Integer.parseInt(id));
        return request.isPresent() && request.get().getPool().getStatus() == Pool.Status.AVAILABLE && request.get().getStatus() == Request.Status.ACCEPTED;
    }

    public boolean canAcceptRequest(final String id) {
        final Optional<Request> request = requestService.findById(Integer.parseInt(id));
        return request.isPresent() &&
                List.of(Pool.Status.AVAILABLE, Pool.Status.DELIVERING).contains(request.get().getPool().getStatus()) &&
                List.of(Request.Status.PENDING, Request.Status.DELIVERED).contains(request.get().getStatus()) &&
                (request.get().getPool().getDownPayment() == 0 || request.get().getDownPaymentDocumentId() != null);
    }

    public boolean canRejectRequest(final String id) {
        final Optional<Request> request = requestService.findById(Integer.parseInt(id));
        return request.isPresent() && request.get().getPool().getStatus() == Pool.Status.AVAILABLE && request.get().getStatus() == Request.Status.PENDING;
    }

    public boolean canDeliverRequest(final String id) {
        final Optional<Request> request = requestService.findById(Integer.parseInt(id));
        return request.isPresent() && request.get().getPool().getStatus() == Pool.Status.DELIVERING &&
                request.get().getStatus() == Request.Status.ACCEPTED &&
                request.get().getFinalPaymentDocumentId() != null;
    }

    public boolean canChangeRequestStatus(final String id, final String statusStr) {
        if (statusStr == null || statusStr.isEmpty()) {
            return false;
        }

        final Request.Status newStatus;
        try {
            newStatus = Request.Status.valueOf(statusStr);
        } catch (IllegalArgumentException e) {
            return false;
        }

        return switch (newStatus) {
            case PENDING -> canAwaitRequest(id);
            case ACCEPTED -> canAcceptRequest(id);
            case REJECTED -> canRejectRequest(id);
            case DELIVERED -> canDeliverRequest(id);
        };
    }

    public boolean hasInteractedWithProduct(final AuthUser authUser, final String id) {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("pool.product_id", Integer.valueOf(id), QueryCondition.EQUALS, false);
        conditions.put("pool.status", Pool.Status.FINISHED.ordinal(), QueryCondition.EQUALS, false);
        conditions.put("r.status", Request.Status.DELIVERED.ordinal(), QueryCondition.EQUALS, false);
        conditions.put("r.user_id", authUser.getUserId(), QueryCondition.EQUALS, false);
        final Optional<Request> request = requestService.filter(conditions, 0, null, false).getList().stream().findFirst();
        return request.isPresent();
    }

    public boolean hasNotReviewedProduct(final AuthUser authUser, final String id) {
        final Optional<Review> review = reviewService.findByUserAndProduct(authUser.getUserId(), Integer.parseInt(id));
        return review.isEmpty();
    }

    public boolean isNotReceipt(final Authentication auth, final String id) {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("r.down_payment_document_id", Integer.valueOf(id), QueryCondition.EQUALS, true);
        conditions.put("r.final_payment_document_id", Integer.valueOf(id), QueryCondition.EQUALS, false);
        final Optional<Request> request = requestService.filter(conditions, 0, null, false).getList().stream().findFirst();
        if (request.isEmpty())
            return true;
        if (!(auth.getPrincipal() instanceof AuthUser u))
            return false;
        final Optional<User> user = userService.findById(u.getUserId());
        return user.isPresent() && (request.get().getUser().getId() == user.get().getId() ||
                request.get().getPool().getProduct().getCompany().getId() == user.get().getCompany().getId());
    }

    public boolean isUserInCompanyProductPool(final AuthUser authUser, final String userId) {
        final Optional<User> currentUser = userService.findById(authUser.getUserId());
        if (currentUser.isEmpty() || currentUser.get().getCompany() == null)
            return false;

        final int companyId = currentUser.get().getCompany().getId();
        final QueryArguments conditions = new QueryArguments();
        conditions.put("r.user_id", Integer.parseInt(userId), QueryCondition.EQUALS, false);
        conditions.put("product.company_id", companyId, QueryCondition.EQUALS, false);
        final Optional<Request> request = requestService.filter(conditions, 0, null, false).getList().stream().findFirst();
        return request.isPresent();
    }

}
