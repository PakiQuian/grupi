package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.RequestDao;
import ar.edu.itba.paw.interfaces.exception.InvalidDocumentVisibilityException;
import ar.edu.itba.paw.interfaces.exception.PoolNotFoundException;
import ar.edu.itba.paw.interfaces.exception.RequestNotFoundException;
import ar.edu.itba.paw.interfaces.service.*;
import ar.edu.itba.paw.models.db.*;
import ar.edu.itba.paw.models.paginator.Paginator;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

@RunWith(MockitoJUnitRunner.class)
public class RequestServiceImplTest {

    @Mock
    private RequestDao requestDao;

    @Mock
    private PoolService poolService;

    @Mock
    private DocumentService documentService;

    @Mock
    private EmailService emailService;

    @Mock
    private UserService userService;

    @InjectMocks
    private RequestServiceImpl requestService;

    // Tests for create
    @Test
    public void testCreateRequestSuccessfully() {
        int quantity = 10;
        User user = Mockito.mock(User.class);
        String poolUri = "/api/pools/1";
        Pool pool = Mockito.mock(Pool.class);
        Request request = Mockito.mock(Request.class);

        Mockito.when(poolService.findById(1)).thenReturn(Optional.of(pool));
        Mockito.when(requestDao.create(quantity, user, pool)).thenReturn(request);

        Request result = requestService.create(quantity, user, poolUri);

        Assert.assertNotNull(result);
        Assert.assertEquals(request, result);
        Mockito.verify(poolService, Mockito.times(1)).findById(1);
        Mockito.verify(requestDao, Mockito.times(1)).create(quantity, user, pool);
        Mockito.verify(emailService, Mockito.times(1)).sendRequestMadeEmail(Mockito.eq(request), Mockito.any());
    }

    @Test
    public void testCreateRequestWithNonExistentPool() {
        int quantity = 10;
        User user = Mockito.mock(User.class);
        String poolUri = "/api/pools/999";

        Mockito.when(poolService.findById(999)).thenReturn(Optional.empty());

        Assert.assertThrows(PoolNotFoundException.class, () ->
                requestService.create(quantity, user, poolUri)
        );
    }

    // Tests for edit
    @Test
    public void testEditRequestSuccessfully() {
        int requestId = 1;
        int newQuantity = 20;
        Request request = Mockito.mock(Request.class);
        Document downPayment = Mockito.mock(Document.class);
        Document finalPayment = Mockito.mock(Document.class);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(request.getDownPayment()).thenReturn(downPayment);
        Mockito.when(request.getFinalPayment()).thenReturn(finalPayment);

        Request result = requestService.edit(requestId, newQuantity);

        Assert.assertNotNull(result);
        Assert.assertEquals(request, result);
        Mockito.verify(requestDao, Mockito.times(1)).edit(requestId, newQuantity, downPayment, finalPayment);
    }

    @Test
    public void testEditNonExistentRequest() {
        int requestId = 999;
        int newQuantity = 20;

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.empty());

        Assert.assertThrows(RequestNotFoundException.class, () ->
                requestService.edit(requestId, newQuantity)
        );
    }

    // Tests for uploadDownPaymentReceipt
    @Test
    public void testUploadDownPaymentReceiptSuccessfully() {
        int requestId = 1;
        Document downPayment = Mockito.mock(Document.class);
        Request request = Mockito.mock(Request.class);
        Document finalPayment = Mockito.mock(Document.class);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(downPayment.isPublic()).thenReturn(false);
        Mockito.when(request.getQuantity()).thenReturn(10);
        Mockito.when(request.getFinalPayment()).thenReturn(finalPayment);

        requestService.uploadDownPaymentReceipt(requestId, downPayment);

        Mockito.verify(requestDao, Mockito.times(1)).edit(requestId, 10, downPayment, finalPayment);
    }

    @Test
    public void testUploadDownPaymentReceiptWithPublicDocument() {
        int requestId = 1;
        Document downPayment = Mockito.mock(Document.class);
        Request request = Mockito.mock(Request.class);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(downPayment.isPublic()).thenReturn(true);

        Assert.assertThrows(InvalidDocumentVisibilityException.class, () ->
                requestService.uploadDownPaymentReceipt(requestId, downPayment)
        );
    }

    @Test
    public void testUploadDownPaymentReceiptWithNull() {
        int requestId = 1;
        Request request = Mockito.mock(Request.class);
        Document finalPayment = Mockito.mock(Document.class);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(request.getQuantity()).thenReturn(10);
        Mockito.when(request.getFinalPayment()).thenReturn(finalPayment);

        requestService.uploadDownPaymentReceipt(requestId, null);

        Mockito.verify(requestDao, Mockito.times(1)).edit(requestId, 10, null, finalPayment);
    }

    // Tests for uploadFinalPaymentReceipt
    @Test
    public void testUploadFinalPaymentReceiptSuccessfully() {
        int requestId = 1;
        Document finalPayment = Mockito.mock(Document.class);
        Request request = Mockito.mock(Request.class);
        Document downPayment = Mockito.mock(Document.class);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(finalPayment.isPublic()).thenReturn(false);
        Mockito.when(request.getQuantity()).thenReturn(10);
        Mockito.when(request.getDownPayment()).thenReturn(downPayment);

        requestService.uploadFinalPaymentReceipt(requestId, finalPayment);

        Mockito.verify(requestDao, Mockito.times(1)).edit(requestId, 10, downPayment, finalPayment);
    }

    @Test
    public void testUploadFinalPaymentReceiptWithPublicDocument() {
        int requestId = 1;
        Document finalPayment = Mockito.mock(Document.class);
        Request request = Mockito.mock(Request.class);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(finalPayment.isPublic()).thenReturn(true);

        Assert.assertThrows(InvalidDocumentVisibilityException.class, () ->
                requestService.uploadFinalPaymentReceipt(requestId, finalPayment)
        );
    }

    // Tests for delete
    @Test
    public void testDeleteRequestSuccessfully() {
        int requestId = 1;
        Request request = Mockito.mock(Request.class);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));

        requestService.delete(requestId);

        Mockito.verify(emailService, Mockito.times(1)).sendRequestDeletedEmail(Mockito.eq(request), Mockito.any());
        Mockito.verify(requestDao, Mockito.times(1)).delete(requestId);
    }

    @Test
    public void testDeleteNonExistentRequest() {
        int requestId = 999;

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.empty());

        Assert.assertThrows(RequestNotFoundException.class, () ->
                requestService.delete(requestId)
        );
    }

    // Tests for setStatus
    @Test
    public void testSetStatusToAccepted() {
        int requestId = 1;
        Request request = Mockito.mock(Request.class);
        Pool pool = Mockito.mock(Pool.class);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(request.getStatus()).thenReturn(Request.Status.PENDING);
        Mockito.when(request.getPool()).thenReturn(pool);
        Mockito.when(pool.getRequests()).thenReturn(new HashSet<>());

        Request.Status oldStatus = requestService.setStatus(requestId, Request.Status.ACCEPTED);

        Assert.assertEquals(Request.Status.PENDING, oldStatus);
        Mockito.verify(requestDao, Mockito.times(1)).setStatus(requestId, Request.Status.ACCEPTED);
        Mockito.verify(emailService, Mockito.times(1)).sendRequestAcceptedEmail(Mockito.eq(request), Mockito.any());
    }

    @Test
    public void testSetStatusToRejected() {
        int requestId = 1;
        Request request = Mockito.mock(Request.class);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(request.getStatus()).thenReturn(Request.Status.PENDING);

        Request.Status oldStatus = requestService.setStatus(requestId, Request.Status.REJECTED);

        Assert.assertEquals(Request.Status.PENDING, oldStatus);
        Mockito.verify(requestDao, Mockito.times(1)).setStatus(requestId, Request.Status.REJECTED);
        Mockito.verify(emailService, Mockito.times(1)).sendRequestRejectedEmail(Mockito.eq(request), Mockito.any());
    }

    @Test
    public void testSetStatusToDelivered() {
        int requestId = 1;
        Request request = Mockito.mock(Request.class);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(request.getStatus()).thenReturn(Request.Status.ACCEPTED);

        Request.Status oldStatus = requestService.setStatus(requestId, Request.Status.DELIVERED);

        Assert.assertEquals(Request.Status.ACCEPTED, oldStatus);
        Mockito.verify(requestDao, Mockito.times(1)).setStatus(requestId, Request.Status.DELIVERED);
        Mockito.verify(emailService, Mockito.times(1)).sendRequestDeliveredEmail(Mockito.eq(request), Mockito.any());
    }

    @Test
    public void testSetStatusToPending() {
        int requestId = 1;
        Request request = Mockito.mock(Request.class);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(request.getStatus()).thenReturn(Request.Status.ACCEPTED);

        Request.Status oldStatus = requestService.setStatus(requestId, Request.Status.PENDING);

        Assert.assertEquals(Request.Status.ACCEPTED, oldStatus);
        Mockito.verify(requestDao, Mockito.times(1)).setStatus(requestId, Request.Status.PENDING);
        Mockito.verify(emailService, Mockito.never()).sendRequestAcceptedEmail(Mockito.any(), Mockito.any());
    }

    // Tests for patchRequest
    @Test
    public void testPatchRequestQuantityOnly() {
        int requestId = 1;
        int newQuantity = 15;
        Request request = Mockito.mock(Request.class);
        Document downPayment = Mockito.mock(Document.class);
        Document finalPayment = Mockito.mock(Document.class);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(request.getDownPayment()).thenReturn(downPayment);
        Mockito.when(request.getFinalPayment()).thenReturn(finalPayment);

        requestService.patchRequest(requestId, newQuantity, null, null, null);

        Mockito.verify(requestDao, Mockito.times(1)).edit(requestId, newQuantity, downPayment, finalPayment);
    }

    @Test
    public void testPatchRequestStatusOnly() {
        int requestId = 1;
        String status = "ACCEPTED";
        Request request = Mockito.mock(Request.class);
        Pool pool = Mockito.mock(Pool.class);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(request.getStatus()).thenReturn(Request.Status.PENDING);
        Mockito.when(request.getPool()).thenReturn(pool);
        Mockito.when(pool.getRequests()).thenReturn(new HashSet<>());

        requestService.patchRequest(requestId, null, status, null, null);

        Mockito.verify(requestDao, Mockito.times(1)).setStatus(requestId, Request.Status.ACCEPTED);
    }

    @Test
    public void testPatchRequestDownPaymentOnly() {
        int requestId = 1;
        String downPaymentUri = "/api/documents/5";
        Request request = Mockito.mock(Request.class);
        Document downPayment = Mockito.mock(Document.class);
        Document finalPayment = Mockito.mock(Document.class);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(request.getQuantity()).thenReturn(10);
        Mockito.when(request.getFinalPayment()).thenReturn(finalPayment);
        Mockito.when(documentService.findById(5)).thenReturn(Optional.of(downPayment));
        Mockito.when(downPayment.isPublic()).thenReturn(false);

        requestService.patchRequest(requestId, null, null, downPaymentUri, null);

        Mockito.verify(requestDao, Mockito.times(1)).edit(requestId, 10, downPayment, finalPayment);
    }

    @Test
    public void testPatchRequestWithPublicDownPayment() {
        int requestId = 1;
        String downPaymentUri = "/api/documents/5";
        Request request = Mockito.mock(Request.class);
        Document downPayment = Mockito.mock(Document.class);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(documentService.findById(5)).thenReturn(Optional.of(downPayment));
        Mockito.when(downPayment.isPublic()).thenReturn(true);

        Assert.assertThrows(InvalidDocumentVisibilityException.class, () ->
                requestService.patchRequest(requestId, null, null, downPaymentUri, null)
        );
    }

    // Tests for findById
    @Test
    public void testFindByIdExists() {
        int requestId = 1;
        Request request = Mockito.mock(Request.class);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));

        Optional<Request> result = requestService.findById(requestId);

        Assert.assertTrue(result.isPresent());
        Assert.assertEquals(request, result.get());
    }

    @Test
    public void testFindByIdNotExists() {
        int requestId = 999;

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.empty());

        Optional<Request> result = requestService.findById(requestId);

        Assert.assertFalse(result.isPresent());
    }

    // Tests for findFinishedByProductAndUser
    @Test
    public void testFindFinishedByProductAndUserExists() {
        int productId = 1;
        int userId = 10;
        Request request = Mockito.mock(Request.class);

        Mockito.when(requestDao.findFinishedByProductAndUser(productId, userId)).thenReturn(Optional.of(request));

        Optional<Request> result = requestService.findFinishedByProductAndUser(productId, userId);

        Assert.assertTrue(result.isPresent());
        Assert.assertEquals(request, result.get());
    }

    @Test
    public void testFindFinishedByProductAndUserNotExists() {
        int productId = 1;
        int userId = 10;

        Mockito.when(requestDao.findFinishedByProductAndUser(productId, userId)).thenReturn(Optional.empty());

        Optional<Request> result = requestService.findFinishedByProductAndUser(productId, userId);

        Assert.assertFalse(result.isPresent());
    }

    // Tests for findByCompanyAndUser
    @Test
    public void testFindByCompanyAndUserExists() {
        int companyId = 1;
        int userId = 10;
        Request request = Mockito.mock(Request.class);

        Mockito.when(requestDao.findByCompanyAndUser(companyId, userId)).thenReturn(Optional.of(request));

        Optional<Request> result = requestService.findByCompanyAndUser(companyId, userId);

        Assert.assertTrue(result.isPresent());
        Assert.assertEquals(request, result.get());
    }

    // Tests for findByPayment
    @Test
    public void testFindByPaymentExists() {
        int paymentId = 1;
        Request request = Mockito.mock(Request.class);

        Mockito.when(requestDao.findByPayment(paymentId)).thenReturn(Optional.of(request));

        Optional<Request> result = requestService.findByPayment(paymentId);

        Assert.assertTrue(result.isPresent());
        Assert.assertEquals(request, result.get());
    }

    // Tests for filter
    @Test
    public void testFilterWithAllParameters() {
        String search = "test";
        Integer companyId = 1;
        Integer productId = 2;
        String poolStatusStr = "AVAILABLE";
        String requestStatusStr = "PENDING";
        Integer poolId = 3;
        Integer userId = 4;
        int page = 0;
        String orderBy = "id";
        boolean desc = false;
        Request request = Mockito.mock(Request.class);
        Paginator<Request> paginator = new Paginator<>(Collections.singletonList(request), page, 12, 1);

        Mockito.when(requestDao.filter(search, companyId, productId, poolStatusStr, requestStatusStr, poolId, userId, page, orderBy, desc))
                .thenReturn(paginator);

        Paginator<Request> result = requestService.filter(search, companyId, productId, poolStatusStr, requestStatusStr, poolId, userId, page, orderBy, desc);

        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.getList().size());
    }

    // Tests for canDeleteRequest
    @Test
    public void testCanDeleteRequestWhenAllowed() {
        int requestId = 1;
        int userId = 10;
        Request request = Mockito.mock(Request.class);
        Pool pool = Mockito.mock(Pool.class);
        User user = Mockito.mock(User.class);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(request.getPool()).thenReturn(pool);
        Mockito.when(request.getUser()).thenReturn(user);
        Mockito.when(user.getId()).thenReturn(userId);
        Mockito.when(pool.getStatus()).thenReturn(Pool.Status.AVAILABLE);
        Mockito.when(request.getStatus()).thenReturn(Request.Status.PENDING);

        boolean result = requestService.canDeleteRequest(requestId, userId);

        Assert.assertTrue(result);
    }

    @Test
    public void testCanDeleteRequestWhenDifferentUser() {
        int requestId = 1;
        int userId = 10;
        Request request = Mockito.mock(Request.class);
        Pool pool = Mockito.mock(Pool.class);
        User user = Mockito.mock(User.class);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(request.getPool()).thenReturn(pool);
        Mockito.when(request.getUser()).thenReturn(user);
        Mockito.when(user.getId()).thenReturn(99);

        boolean result = requestService.canDeleteRequest(requestId, userId);

        Assert.assertFalse(result);
    }

    @Test
    public void testCanDeleteRequestWhenRequestNotFound() {
        int requestId = 999;
        int userId = 10;

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.empty());

        boolean result = requestService.canDeleteRequest(requestId, userId);

        Assert.assertFalse(result);
    }

    // Tests for canUpdateRequestQuantity
    @Test
    public void testCanUpdateRequestQuantityWhenAllowed() {
        int requestId = 1;
        Request request = Mockito.mock(Request.class);
        Pool pool = Mockito.mock(Pool.class);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(request.getPool()).thenReturn(pool);
        Mockito.when(pool.getStatus()).thenReturn(Pool.Status.AVAILABLE);
        Mockito.when(request.getStatus()).thenReturn(Request.Status.PENDING);
        Mockito.when(request.getDownPayment()).thenReturn(null);

        boolean result = requestService.canUpdateRequestQuantity(requestId);

        Assert.assertTrue(result);
    }

    @Test
    public void testCanUpdateRequestQuantityWhenHasDownPayment() {
        int requestId = 1;
        Request request = Mockito.mock(Request.class);
        Pool pool = Mockito.mock(Pool.class);
        Document downPayment = Mockito.mock(Document.class);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(request.getPool()).thenReturn(pool);
        Mockito.when(pool.getStatus()).thenReturn(Pool.Status.AVAILABLE);
        Mockito.when(request.getStatus()).thenReturn(Request.Status.PENDING);
        Mockito.when(request.getDownPayment()).thenReturn(downPayment);

        boolean result = requestService.canUpdateRequestQuantity(requestId);

        Assert.assertFalse(result);
    }

    // Tests for canChangeRequestStatus
    @Test
    public void testCanChangeRequestStatusToPendingFromAccepted() {
        int requestId = 1;
        Request request = Mockito.mock(Request.class);
        Pool pool = Mockito.mock(Pool.class);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(request.getPool()).thenReturn(pool);
        Mockito.when(pool.getStatus()).thenReturn(Pool.Status.AVAILABLE);
        Mockito.when(request.getStatus()).thenReturn(Request.Status.ACCEPTED);

        boolean result = requestService.canChangeRequestStatus(requestId, Request.Status.PENDING);

        Assert.assertTrue(result);
    }

    @Test
    public void testCanChangeRequestStatusToAcceptedFromPending() {
        int requestId = 1;
        Request request = Mockito.mock(Request.class);
        Pool pool = Mockito.mock(Pool.class);
        Document downPayment = Mockito.mock(Document.class);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(request.getPool()).thenReturn(pool);
        Mockito.when(pool.getStatus()).thenReturn(Pool.Status.AVAILABLE);
        Mockito.when(request.getStatus()).thenReturn(Request.Status.PENDING);
        Mockito.when(pool.getDownPayment()).thenReturn(100);
        Mockito.when(request.getDownPayment()).thenReturn(downPayment);

        boolean result = requestService.canChangeRequestStatus(requestId, Request.Status.ACCEPTED);

        Assert.assertTrue(result);
    }

    @Test
    public void testCanChangeRequestStatusToDeliveredFromAccepted() {
        int requestId = 1;
        Request request = Mockito.mock(Request.class);
        Pool pool = Mockito.mock(Pool.class);
        Document finalPayment = Mockito.mock(Document.class);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(request.getPool()).thenReturn(pool);
        Mockito.when(pool.getStatus()).thenReturn(Pool.Status.DELIVERING);
        Mockito.when(request.getStatus()).thenReturn(Request.Status.ACCEPTED);
        Mockito.when(request.getFinalPayment()).thenReturn(finalPayment);

        boolean result = requestService.canChangeRequestStatus(requestId, Request.Status.DELIVERED);

        Assert.assertTrue(result);
    }

    @Test
    public void testCanChangeRequestStatusWhenRequestNotFound() {
        int requestId = 999;

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.empty());

        boolean result = requestService.canChangeRequestStatus(requestId, Request.Status.ACCEPTED);

        Assert.assertFalse(result);
    }

    // Tests for isRequestOwner
    @Test
    public void testIsRequestOwnerWhenUserIsOwner() {
        int requestId = 1;
        int userId = 10;
        Request request = Mockito.mock(Request.class);
        User user = Mockito.mock(User.class);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(request.getUser()).thenReturn(user);
        Mockito.when(user.getId()).thenReturn(userId);

        boolean result = requestService.isRequestOwner(requestId, userId);

        Assert.assertTrue(result);
    }

    @Test
    public void testIsRequestOwnerWhenUserIsNotOwner() {
        int requestId = 1;
        int userId = 10;
        Request request = Mockito.mock(Request.class);
        User user = Mockito.mock(User.class);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(request.getUser()).thenReturn(user);
        Mockito.when(user.getId()).thenReturn(99);

        boolean result = requestService.isRequestOwner(requestId, userId);

        Assert.assertFalse(result);
    }

    // Tests for isRequestPoolOwner
    @Test
    public void testIsRequestPoolOwnerWhenUserIsOwner() {
        int requestId = 1;
        int userId = 10;
        Request request = Mockito.mock(Request.class);
        Pool pool = Mockito.mock(Pool.class);
        Product product = Mockito.mock(Product.class);
        Company company = Mockito.mock(Company.class);
        User user = Mockito.mock(User.class);
        Company userCompany = Mockito.mock(Company.class);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(request.getPool()).thenReturn(pool);
        Mockito.when(pool.getProduct()).thenReturn(product);
        Mockito.when(product.getCompany()).thenReturn(company);
        Mockito.when(company.getId()).thenReturn(5);
        Mockito.when(userService.findById(userId)).thenReturn(Optional.of(user));
        Mockito.when(user.getCompany()).thenReturn(userCompany);
        Mockito.when(userCompany.getId()).thenReturn(5);

        boolean result = requestService.isRequestPoolOwner(requestId, userId);

        Assert.assertTrue(result);
    }

    @Test
    public void testIsRequestPoolOwnerWhenUserHasNoCompany() {
        int requestId = 1;
        int userId = 10;
        Request request = Mockito.mock(Request.class);
        Pool pool = Mockito.mock(Pool.class);
        Product product = Mockito.mock(Product.class);
        Company company = Mockito.mock(Company.class);
        User user = Mockito.mock(User.class);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(request.getPool()).thenReturn(pool);
        Mockito.when(pool.getProduct()).thenReturn(product);
        Mockito.when(product.getCompany()).thenReturn(company);
        Mockito.when(userService.findById(userId)).thenReturn(Optional.of(user));
        Mockito.when(user.getCompany()).thenReturn(null);

        boolean result = requestService.isRequestPoolOwner(requestId, userId);

        Assert.assertFalse(result);
    }

    // Tests for canAccessRequestReceipt
    @Test
    public void testCanAccessRequestReceiptWhenRequestOwner() {
        int documentId = 1;
        int userId = 10;
        Request request = Mockito.mock(Request.class);
        User user = Mockito.mock(User.class);
        Pool pool = Mockito.mock(Pool.class);
        Product product = Mockito.mock(Product.class);
        Company company = Mockito.mock(Company.class);

        Mockito.when(requestDao.findByPayment(documentId)).thenReturn(Optional.of(request));
        Mockito.when(request.getUser()).thenReturn(user);
        Mockito.when(user.getId()).thenReturn(userId);
        Mockito.when(request.getPool()).thenReturn(pool);
        Mockito.when(pool.getProduct()).thenReturn(product);
        Mockito.when(product.getCompany()).thenReturn(company);

        boolean result = requestService.canAccessRequestReceipt(documentId, userId, null);

        Assert.assertTrue(result);
    }

    @Test
    public void testCanAccessRequestReceiptWhenCompanyOwner() {
        int documentId = 1;
        int userId = 99;
        Integer companyId = 5;
        Request request = Mockito.mock(Request.class);
        User user = Mockito.mock(User.class);
        Pool pool = Mockito.mock(Pool.class);
        Product product = Mockito.mock(Product.class);
        Company company = Mockito.mock(Company.class);

        Mockito.when(requestDao.findByPayment(documentId)).thenReturn(Optional.of(request));
        Mockito.when(request.getUser()).thenReturn(user);
        Mockito.when(user.getId()).thenReturn(10);
        Mockito.when(request.getPool()).thenReturn(pool);
        Mockito.when(pool.getProduct()).thenReturn(product);
        Mockito.when(product.getCompany()).thenReturn(company);
        Mockito.when(company.getId()).thenReturn(companyId);

        boolean result = requestService.canAccessRequestReceipt(documentId, userId, companyId);

        Assert.assertTrue(result);
    }

    @Test
    public void testCanAccessRequestReceiptWhenRequestNotFound() {
        int documentId = 999;
        int userId = 10;

        Mockito.when(requestDao.findByPayment(documentId)).thenReturn(Optional.empty());

        boolean result = requestService.canAccessRequestReceipt(documentId, userId, null);

        Assert.assertTrue(result);
    }

    // Tests for isSameDocument
    @Test
    public void testIsSameDocumentWhenMatches() {
        int requestId = 1;
        String documentUri = "/api/documents/5";
        Request request = Mockito.mock(Request.class);
        Document downPayment = Mockito.mock(Document.class);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(request.getDownPayment()).thenReturn(downPayment);
        Mockito.when(downPayment.getId()).thenReturn(5);

        boolean result = requestService.isSameDocument(requestId, documentUri, true);

        Assert.assertTrue(result);
    }

    @Test
    public void testIsSameDocumentWhenDoesNotMatch() {
        int requestId = 1;
        String documentUri = "/api/documents/10";
        Request request = Mockito.mock(Request.class);
        Document downPayment = Mockito.mock(Document.class);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(request.getDownPayment()).thenReturn(downPayment);
        Mockito.when(downPayment.getId()).thenReturn(5);

        boolean result = requestService.isSameDocument(requestId, documentUri, true);

        Assert.assertFalse(result);
    }

    @Test
    public void testIsSameDocumentBothNull() {
        int requestId = 1;
        Request request = Mockito.mock(Request.class);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(request.getDownPayment()).thenReturn(null);

        boolean result = requestService.isSameDocument(requestId, null, true);

        Assert.assertTrue(result);
    }

    @Test
    public void testIsSameDocumentForFinalPayment() {
        int requestId = 1;
        String documentUri = "/api/documents/7";
        Request request = Mockito.mock(Request.class);
        Document finalPayment = Mockito.mock(Document.class);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(request.getFinalPayment()).thenReturn(finalPayment);
        Mockito.when(finalPayment.getId()).thenReturn(7);

        boolean result = requestService.isSameDocument(requestId, documentUri, false);

        Assert.assertTrue(result);
    }

    @Test
    public void testIsSameDocumentWhenRequestNotFound() {
        int requestId = 999;
        String documentUri = "/api/documents/5";

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.empty());

        boolean result = requestService.isSameDocument(requestId, documentUri, true);

        Assert.assertFalse(result);
    }
}
