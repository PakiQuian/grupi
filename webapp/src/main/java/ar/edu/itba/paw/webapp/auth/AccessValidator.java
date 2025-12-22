package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.interfaces.service.*;
import ar.edu.itba.paw.models.db.*;
import ar.edu.itba.paw.webapp.form.CompanyPatchForm;
import ar.edu.itba.paw.webapp.form.PoolPatchForm;
import ar.edu.itba.paw.webapp.form.RequestPatchForm;
import ar.edu.itba.paw.webapp.form.UserPatchForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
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
    private final CompanyService companyService;
    private final DocumentService documentService;

    @Autowired
    public AccessValidator(final UserService userService, final ProductService productService, final PoolService poolService, final RequestService requestService, final ReviewService reviewService, final CompanyService companyService, DocumentService documentService) {
        this.userService = userService;
        this.productService = productService;
        this.poolService = poolService;
        this.requestService = requestService;
        this.reviewService = reviewService;
        this.companyService = companyService;
        this.documentService = documentService;
    }

    public boolean isUserSelf(final AuthUser authUser, final String userId) {
        return authUser.getUserId() == Integer.parseInt(userId);
    }

    public boolean canUpdateUser(final AuthUser authUser, final String userId, final UserPatchForm form) {
        if (form == null)
            return true;

        final Optional<User> user = userService.findById(Integer.parseInt(userId));
        if (user.isEmpty())
            return false;

        final User originalUser = user.get();

        final boolean changingFirstName = form.getFirstName() != null && !form.getFirstName().equals(originalUser.getFirstName());
        final boolean changingLastName = form.getLastName() != null && !form.getLastName().equals(originalUser.getLastName());
        final boolean changingLocation = form.getLocationUri() != null && !userService.isSameLocation(Integer.parseInt(userId), form.getLocationUri());
        final boolean changingPassword = form.getPassword() != null;
        final boolean changingPreferredLanguage = form.getPreferredLanguage() != null && !form.getPreferredLanguage().equals(originalUser.getPreferredLanguage());
        final boolean changingBlockLevel = form.getBlockLevel() != null && !form.getBlockLevel().equals(originalUser.getBlockLevel());

        final boolean isAdmin = authUser.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));
        final boolean isSelf = isUserSelf(authUser, userId);

        if (isAdmin && !isSelf)
            return !changingFirstName && !changingLastName && !changingLocation && !changingPassword && !changingPreferredLanguage;

        return !changingBlockLevel;
    }

    public boolean isCompanyOwner(final AuthUser authUser, final String companyId) {
        final Optional<User> user = userService.findById(authUser.getUserId());
        return user.isPresent() && user.get().getCompany() != null && user.get().getCompany().getId() == Integer.parseInt(companyId);
    }

    public boolean canUpdateCompany(final AuthUser authUser, final String companyId, final CompanyPatchForm form) {
        if (form == null)
            return true;

        final boolean isAdmin = authUser.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));
        if (!isCompanyOwner(authUser, companyId) && !isAdmin)
            return false;

        final Optional<Company> company = companyService.findById(Integer.parseInt(companyId));
        if (company.isEmpty())
            return false;

        final Company originalCompany = company.get();

        final boolean changingAddress = form.getAddress() != null && !form.getAddress().equals(originalCompany.getAddress());
        final boolean changingEmail = form.getEmail() != null && !form.getEmail().equals(originalCompany.getEmail());
        final boolean changingPhone = form.getPhone() != null && !form.getPhone().equals(originalCompany.getPhone());
        final boolean changingCbu = form.getCbu() != null && !form.getCbu().equals(originalCompany.getCbu());
        final boolean changingImage = form.getImageUri() != null && !companyService.isSameImage(Integer.parseInt(companyId), form.getImageUri());
        final boolean changingValidated = form.getValidated() != null && !form.getValidated().equals(originalCompany.isValidated());

        if (isAdmin)
            return !changingAddress && !changingEmail && !changingPhone && !changingCbu && !changingImage;

        return !changingValidated;
    }

    public boolean isProductOwnerUri(final AuthUser authUser, final String productUri) {
        try {
            final int productId = extractIdFromUri(productUri);
            return isProductOwnerId(authUser, String.valueOf(productId));
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isProductOwnerId(final AuthUser authUser, final String productId) {
        return productService.isProductOwner(Integer.parseInt(productId), authUser.getUserId());
    }

    public boolean canDeleteProduct(final String productId) {
        return productService.canDelete(Integer.parseInt(productId));
    }

    public boolean canUpdatePool(final String poolId, final PoolPatchForm form) {
        if (form == null)
            return true;

        final Optional<Pool> pool = poolService.findById(Integer.parseInt(poolId));
        if (pool.isEmpty())
            return false;

        final Pool originalPool = pool.get();
        final boolean changingStatus = form.getStatus() != null && !form.getStatus().equals(originalPool.getStatus().name());

        if (changingStatus) {
            try {
                final Pool.Status newStatus = Pool.Status.valueOf(form.getStatus());
                return poolService.canChangePoolStatus(Integer.parseInt(poolId), newStatus);
            } catch (IllegalArgumentException e) {
                return false;
            }
        }

        return List.of(Pool.Status.AVAILABLE, Pool.Status.PAUSED).contains(originalPool.getStatus());
    }

    public boolean canCreateRequest(final String poolUri) {
        try {
            final int poolId = extractIdFromUri(poolUri);
            return poolService.canCreateRequest(poolId);
        } catch (Exception e) {
            return false;
        }
    }

    public boolean canUpdateRequest(final AuthUser authUser, final String requestId, final RequestPatchForm form) {
        if (form == null)
            return true;

        final Optional<Request> request = requestService.findById(Integer.parseInt(requestId));
        if (request.isEmpty())
            return false;

        final Request originalRequest = request.get();

        final boolean changingQuantity = form.getQuantity() != null && !form.getQuantity().equals(originalRequest.getQuantity());
        final boolean changingStatus = form.getStatus() != null && !form.getStatus().equals(originalRequest.getStatus().name());
        final boolean changingDownPayment = form.getDownPaymentUri() != null && !requestService.isSameDocument(Integer.parseInt(requestId), form.getDownPaymentUri(), true);
        final boolean changingFinalPayment = form.getFinalPaymentUri() != null && !requestService.isSameDocument(Integer.parseInt(requestId), form.getFinalPaymentUri(), false);

        final boolean isCompanyVerified = authUser.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_COMPANY_VERIFIED"));
        final boolean isClient = authUser.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_CLIENT"));

        if (isCompanyVerified) {
            if (changingQuantity || changingDownPayment || changingFinalPayment)
                return false;
            if (changingStatus) {
                try {
                    final Request.Status newStatus = Request.Status.valueOf(form.getStatus());
                    return requestService.canChangeRequestStatus(Integer.parseInt(requestId), newStatus);
                } catch (IllegalArgumentException e) {
                    return false;
                }
            }
            return true;
        }

        if (isClient) {
            if (changingStatus)
                return false;
            if (changingQuantity)
                return requestService.canUpdateRequestQuantity(Integer.parseInt(requestId));
            return true;
        }

        return false;
    }

    public boolean canDeleteRequest(final AuthUser authUser, final String requestId) {
        return requestService.canDeleteRequest(Integer.parseInt(requestId), authUser.getUserId());
    }

    public boolean hasInteractedWithProduct(final AuthUser authUser, final String productId) {
        final Optional<Request> request = requestService.findFinishedByProductAndUser(Integer.parseInt(productId), authUser.getUserId());
        return request.isPresent();
    }

    public boolean hasNotReviewedProduct(final AuthUser authUser, final String productId) {
        final Optional<Review> review = reviewService.findByUserAndProduct(authUser.getUserId(), Integer.parseInt(productId));
        return review.isEmpty();
    }

    public boolean isPoolOwner(final AuthUser authUser, final String poolId) {
        return poolService.isPoolOwner(Integer.parseInt(poolId), authUser.getUserId());
    }

    public boolean isRequestOwner(final AuthUser authUser, final String requestId) {
        return requestService.isRequestOwner(Integer.parseInt(requestId), authUser.getUserId());
    }

    public boolean isRequestPoolOwner(final AuthUser authUser, final String requestId) {
        return requestService.isRequestPoolOwner(Integer.parseInt(requestId), authUser.getUserId());
    }

    public boolean isReviewOwner(final AuthUser authUser, final String reviewId) {
        final Optional<User> user = userService.findById(authUser.getUserId());
        final Integer companyId = user.isPresent() && user.get().getCompany() != null
                ? user.get().getCompany().getId()
                : null;
        return reviewService.isReviewOwner(Integer.parseInt(reviewId), authUser.getUserId(), companyId);
    }

    public boolean isNotReceipt(final Authentication auth, final String documentId) {
        final Optional<Document> document = documentService.findById(Integer.parseInt(documentId));
        if (document.isEmpty() || document.get().isPublic())
            return true;
        if (!(auth.getPrincipal() instanceof AuthUser u))
            return false;
        final Optional<User> user = userService.findById(u.getUserId());
        final Integer companyId = user.isPresent() && user.get().getCompany() != null
                ? user.get().getCompany().getId()
                : null;
        return requestService.canAccessRequestReceipt(Integer.parseInt(documentId), u.getUserId(), companyId);
    }

    public boolean isUserInCompanyProductPool(final AuthUser authUser, final String userId) {
        final Optional<User> currentUser = userService.findById(authUser.getUserId());
        if (currentUser.isEmpty() || currentUser.get().getCompany() == null)
            return false;

        final int companyId = currentUser.get().getCompany().getId();
        final Optional<Request> request = requestService.findByCompanyAndUser(companyId, Integer.parseInt(userId));
        return request.isPresent();
    }

    // PRIVATE UTILS
    private int extractIdFromUri(final String uri) {
        if (uri == null || uri.isEmpty())
            throw new IllegalArgumentException("URI cannot be null or empty");
        String[] parts = uri.split("/");
        String lastPart = parts[parts.length - 1];
        try {
            return Integer.parseInt(lastPart);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid URI format: last segment must be a number");
        }
    }

}
