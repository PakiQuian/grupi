package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.interfaces.service.*;
import ar.edu.itba.paw.models.db.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class AccessValidator {

    private final UserService userService;
    private final ProductService productService;
    private final PoolService poolService;
    private final RequestService requestService;
    private final ReviewService reviewService;

    @Autowired
    public AccessValidator(final UserService userService, final ProductService productService, final PoolService poolService, final RequestService requestService, final ReviewService reviewService) {
        this.userService = userService;
        this.productService = productService;
        this.poolService = poolService;
        this.requestService = requestService;
        this.reviewService = reviewService;
    }

    public boolean isUserSelf(final AuthUser authUser, final String userId) {
        return authUser.getUserId() == Integer.parseInt(userId);
    }

    public boolean isCompanyOwner(final AuthUser authUser, final String userId) {
        final Optional<User> user = userService.findById(Integer.parseInt(userId));
        return user.isPresent() && user.get().getCompany() != null && user.get().getCompany().getOwner().getId() == authUser.getUserId();
    }

    public boolean canBlockUser(final String userId) {
        final Optional<User> user = userService.findById(Integer.parseInt(userId));
        return user.isPresent() && user.get().getCompany() == null && !user.get().isAdmin() && user.get().getBlockLevel() >= 0 && user.get().getBlockLevel() <= 4;
    }

    public boolean isProductOwner(final AuthUser authUser, final String userId) {
        final Optional<Product> product = productService.findById(Integer.parseInt(userId));
        final Optional<User> user = userService.findById(authUser.getUserId());
        return product.isPresent() && user.isPresent() && product.get().getCompany().getId() == user.get().getCompany().getId();
    }

    public boolean canDeleteProduct(final String productId) {
        return productService.canDelete(Integer.parseInt(productId));
    }

    public boolean isPoolOwner(final AuthUser authUser, final String poolId) {
        final Optional<Pool> pool = poolService.findById(Integer.parseInt(poolId));
        return pool.isPresent() && isProductOwner(authUser, String.valueOf(pool.get().getProduct().getId()));
    }

    public boolean isRequestOwner(final AuthUser authUser, final String requestId) {
        final Optional<Request> request = requestService.findById(Integer.parseInt(requestId));
        final Optional<User> user = userService.findById(authUser.getUserId());
        return request.isPresent() && user.isPresent() && request.get().getUser().getId() == user.get().getId();
    }

    public boolean isRequestPoolOwner(final AuthUser authUser, final String requestId) {
        final Optional<Request> request = requestService.findById(Integer.parseInt(requestId));
        return request.isPresent() && isPoolOwner(authUser, String.valueOf(request.get().getPool().getId()));
    }

    public boolean isReviewOwner(final AuthUser authUser, final String reviewId) {
        final Optional<Review> review = reviewService.findById(Integer.parseInt(reviewId));
        final Optional<User> user = userService.findById(authUser.getUserId());
        return review.isPresent() && user.isPresent()
                && (review.get().getReviewer().getId() == authUser.getUserId()
                || review.get().getProduct().getCompany().getId() == user.get().getCompany().getId());
    }

    public boolean canCreatePool(final AuthUser authUser) {
        final Optional<User> user = userService.findById(authUser.getUserId());
        return user.isPresent() && user.get().getCompany() != null && !user.get().getCompany().getCbu().isEmpty();
    }

    public boolean canEditPool(final String poolId) {
        final Optional<Pool> pool = poolService.findById(Integer.parseInt(poolId));
        return pool.isPresent() && List.of(Pool.Status.AVAILABLE, Pool.Status.PAUSED).contains(pool.get().getStatus());
    }

    public boolean canAwaitPool(final String poolId) {
        final Optional<Pool> pool = poolService.findById(Integer.parseInt(poolId));
        if (pool.isEmpty())
            return false;
        if (pool.get().getStatus() == Pool.Status.DELIVERING && pool.get().getDeliveredRequestsCount() == 0)
            return true;
        return List.of(Pool.Status.AVAILABLE, Pool.Status.PAUSED).contains(pool.get().getStatus());
    }

    public boolean canPausePool(final String poolId) {
        final Optional<Pool> pool = poolService.findById(Integer.parseInt(poolId));
        return pool.isPresent() && pool.get().getStatus() == Pool.Status.AVAILABLE;
    }

    public boolean canCancelPool(final String poolId) {
        final Optional<Pool> pool = poolService.findById(Integer.parseInt(poolId));
        return pool.isPresent() && List.of(Pool.Status.AVAILABLE, Pool.Status.PAUSED).contains(pool.get().getStatus())
                && pool.get().getAcceptedRequestsCount() == 0 && pool.get().getDeliveredRequestsCount() == 0;
    }

    public boolean canDeliverPool(final String poolId) {
        final Optional<Pool> pool = poolService.findById(Integer.parseInt(poolId));
        return pool.isPresent()
                && List.of(Pool.Status.AVAILABLE, Pool.Status.PAUSED).contains(pool.get().getStatus())
                && pool.get().getAcceptedRequestsSum() >= pool.get().getMinQuantity();
    }

    public boolean canFinishPool(final String poolId) {
        final Optional<Pool> pool = poolService.findById(Integer.parseInt(poolId));
        return pool.isPresent() && pool.get().getStatus() == Pool.Status.DELIVERING
                && pool.get().getAcceptedRequestsCount() == 0;
    }

    public boolean canChangePoolStatus(final String poolId, final String statusStr) {
        if (statusStr == null || statusStr.isEmpty())
            return false;

        final Pool.Status newStatus;
        try {
            newStatus = Pool.Status.valueOf(statusStr);
        } catch (IllegalArgumentException e) {
            return false;
        }

        return switch (newStatus) {
            case AVAILABLE -> canAwaitPool(poolId);
            case PAUSED -> canPausePool(poolId);
            case CANCELLED -> canCancelPool(poolId);
            case DELIVERING -> canDeliverPool(poolId);
            case FINISHED -> canFinishPool(poolId);
        };
    }

    public boolean canCreateRequest(final String poolId) {
        final Optional<Pool> pool = poolService.findById(Integer.parseInt(poolId));
        return pool.isPresent() && pool.get().getStatus() == Pool.Status.AVAILABLE;
    }

    public boolean canEditRequest(final String requestId) {
        final Optional<Request> request = requestService.findById(Integer.parseInt(requestId));
        // TODO: revisar que capaz hay que moverlo a service por LAZY fetching
        return request.isPresent()
                && List.of(Pool.Status.AVAILABLE, Pool.Status.PAUSED).contains(request.get().getPool().getStatus())
                && request.get().getStatus() == Request.Status.PENDING
                && request.get().getDownPayment() == null;
    }

    public boolean canDeleteRequest(final AuthUser authUser, final String requestId) {
        final Optional<Request> request = requestService.findById(Integer.parseInt(requestId));
        return request.isPresent()
                && request.get().getUser().getId() == authUser.getUserId()
                && List.of(Pool.Status.AVAILABLE, Pool.Status.PAUSED).contains(request.get().getPool().getStatus())
                && request.get().getStatus() == Request.Status.PENDING;
    }

    public boolean canAwaitRequest(final String requestId) {
        final Optional<Request> request = requestService.findById(Integer.parseInt(requestId));
        return request.isPresent() && request.get().getPool().getStatus() == Pool.Status.AVAILABLE
                && request.get().getStatus() == Request.Status.ACCEPTED;
    }

    public boolean canAcceptRequest(final String requestId) {
        final Optional<Request> request = requestService.findById(Integer.parseInt(requestId));
        // TODO: revisar que capaz hay que moverlo a service por LAZY fetching
        return request.isPresent()
                && List.of(Pool.Status.AVAILABLE, Pool.Status.DELIVERING).contains(request.get().getPool().getStatus())
                && List.of(Request.Status.PENDING, Request.Status.DELIVERED).contains(request.get().getStatus())
                && (request.get().getPool().getDownPayment() == 0 || request.get().getDownPayment() != null);
    }

    public boolean canRejectRequest(final String requestId) {
        final Optional<Request> request = requestService.findById(Integer.parseInt(requestId));
        return request.isPresent() && request.get().getPool().getStatus() == Pool.Status.AVAILABLE
                && request.get().getStatus() == Request.Status.PENDING;
    }

    public boolean canDeliverRequest(final String requestId) {
        final Optional<Request> request = requestService.findById(Integer.parseInt(requestId));
        // TODO: revisar que capaz hay que moverlo a service por LAZY fetching
        return request.isPresent()
                && request.get().getPool().getStatus() == Pool.Status.DELIVERING
                && request.get().getStatus() == Request.Status.ACCEPTED
                && request.get().getFinalPayment() != null;
    }

    public boolean canChangeRequestStatus(final String requestId, final String statusStr) {
        if (statusStr == null || statusStr.isEmpty())
            return false;

        final Request.Status newStatus;
        try {
            newStatus = Request.Status.valueOf(statusStr);
        } catch (IllegalArgumentException e) {
            return false;
        }

        return switch (newStatus) {
            case PENDING -> canAwaitRequest(requestId);
            case ACCEPTED -> canAcceptRequest(requestId);
            case REJECTED -> canRejectRequest(requestId);
            case DELIVERED -> canDeliverRequest(requestId);
        };
    }

    public boolean hasInteractedWithProduct(final AuthUser authUser, final String productId) {
        final Optional<Request> request = requestService.findFinishedByProductAndUser(Integer.parseInt(productId), authUser.getUserId());
        return request.isPresent();
    }

    public boolean hasNotReviewedProduct(final AuthUser authUser, final String productId) {
        final Optional<Review> review = reviewService.findByUserAndProduct(authUser.getUserId(), Integer.parseInt(productId));
        return review.isEmpty();
    }

    public boolean isNotReceipt(final Authentication auth, final String documentId) {
        final Optional<Request> request = requestService.findByPayment(Integer.parseInt(documentId));
        if (request.isEmpty())
            return true;
        if (!(auth.getPrincipal() instanceof AuthUser u))
            return false;
        final Optional<User> user = userService.findById(u.getUserId());
        return user.isPresent()
                && (request.get().getUser().getId() == user.get().getId()
                || request.get().getPool().getProduct().getCompany().getId() == user.get().getCompany().getId());
    }

    public boolean isUserInCompanyProductPool(final AuthUser authUser, final String userId) {
        final Optional<User> currentUser = userService.findById(authUser.getUserId());
        if (currentUser.isEmpty() || currentUser.get().getCompany() == null)
            return false;

        final int companyId = currentUser.get().getCompany().getId();
        final Optional<Request> request = requestService.findByCompanyAndUser(companyId, Integer.parseInt(userId));
        return request.isPresent();
    }

}
