package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.RequestDao;
import ar.edu.itba.paw.interfaces.exception.InvalidDocumentVisibilityException;
import ar.edu.itba.paw.interfaces.exception.PoolNotFoundException;
import ar.edu.itba.paw.interfaces.exception.RequestNotFoundException;
import ar.edu.itba.paw.interfaces.service.DocumentService;
import ar.edu.itba.paw.interfaces.service.EmailService;
import ar.edu.itba.paw.interfaces.service.PoolService;
import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.db.*;
import ar.edu.itba.paw.models.paginator.Paginator;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Optional;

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
        Product product = Mockito.mock(Product.class);
        Category category = Mockito.mock(Category.class);
        Location location = Mockito.mock(Location.class);
        Request request = Mockito.mock(Request.class);

        // Configure mocks to return values
        Mockito.when(user.getEmail()).thenReturn("test@example.com");
        Mockito.when(user.getPreferredLanguage()).thenReturn("en");
        Mockito.when(pool.getId()).thenReturn(1);
        Mockito.when(product.getName()).thenReturn("Test Product");
        Mockito.when(product.getPrice()).thenReturn(100.0);
        Mockito.when(category.getName()).thenReturn("TestCategory");
        Mockito.when(location.getName()).thenReturn("TestLocation");
        Mockito.when(pool.getDownPayment()).thenReturn(50);

        Mockito.when(poolService.findById(1)).thenReturn(Optional.of(pool));
        Mockito.when(requestDao.create(quantity, user, pool)).thenReturn(request);
        Mockito.when(pool.getProduct()).thenReturn(product);
        Mockito.when(product.getCategory()).thenReturn(category);
        Mockito.when(pool.getLocation()).thenReturn(location);

        Request result = requestService.create(quantity, user, poolUri);

        Assert.assertNotNull(result);
        Assert.assertEquals(request, result);
        Mockito.verify(poolService, Mockito.times(1)).findById(1);
        Mockito.verify(requestDao, Mockito.times(1)).create(quantity, user, pool);
        Mockito.verify(emailService, Mockito.times(1)).sendRequestMadeEmail(Mockito.any(String.class), Mockito.any(String.class), Mockito.anyInt(), Mockito.any(String.class), Mockito.anyDouble(), Mockito.any(String.class), Mockito.any(String.class), Mockito.anyInt(), Mockito.anyInt(), Mockito.any(Locale.class));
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

    // Tests for delete
    @Test
    public void testDeleteRequestSuccessfully() {
        int requestId = 1;
        Request request = Mockito.mock(Request.class);
        Pool pool = Mockito.mock(Pool.class);
        Product product = Mockito.mock(Product.class);
        Category category = Mockito.mock(Category.class);
        Location location = Mockito.mock(Location.class);
        User user = Mockito.mock(User.class);

        Mockito.when(user.getEmail()).thenReturn("test@example.com");
        Mockito.when(user.getPreferredLanguage()).thenReturn("en");
        Mockito.when(pool.getId()).thenReturn(1);
        Mockito.when(product.getName()).thenReturn("Test Product");
        Mockito.when(product.getPrice()).thenReturn(100.0);
        Mockito.when(category.getName()).thenReturn("TestCategory");
        Mockito.when(location.getName()).thenReturn("TestLocation");
        Mockito.when(request.getQuantity()).thenReturn(10);
        Mockito.when(pool.getDownPayment()).thenReturn(50);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(request.getPool()).thenReturn(pool);
        Mockito.when(pool.getProduct()).thenReturn(product);
        Mockito.when(product.getCategory()).thenReturn(category);
        Mockito.when(pool.getLocation()).thenReturn(location);
        Mockito.when(request.getUser()).thenReturn(user);

        requestService.delete(requestId);

        Mockito.verify(emailService, Mockito.times(1)).sendRequestDeletedEmail(Mockito.any(String.class), Mockito.any(String.class), Mockito.anyInt(), Mockito.any(String.class), Mockito.anyDouble(), Mockito.any(String.class), Mockito.any(String.class), Mockito.anyInt(), Mockito.anyInt(), Mockito.any(Locale.class));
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
        Product product = Mockito.mock(Product.class);
        Category category = Mockito.mock(Category.class);
        Location location = Mockito.mock(Location.class);
        User user = Mockito.mock(User.class);

        Mockito.when(user.getEmail()).thenReturn("test@example.com");
        Mockito.when(user.getPreferredLanguage()).thenReturn("en");
        Mockito.when(pool.getId()).thenReturn(1);
        Mockito.when(product.getName()).thenReturn("Test Product");
        Mockito.when(product.getPrice()).thenReturn(100.0);
        Mockito.when(category.getName()).thenReturn("TestCategory");
        Mockito.when(location.getName()).thenReturn("TestLocation");
        Mockito.when(request.getQuantity()).thenReturn(10);
        Mockito.when(pool.getDownPayment()).thenReturn(50);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(request.getStatus()).thenReturn(Request.Status.PENDING);
        Mockito.when(request.getPool()).thenReturn(pool);
        Mockito.when(pool.getProduct()).thenReturn(product);
        Mockito.when(product.getCategory()).thenReturn(category);
        Mockito.when(pool.getLocation()).thenReturn(location);
        Mockito.when(request.getUser()).thenReturn(user);

        Request.Status oldStatus = requestService.setStatus(requestId, Request.Status.ACCEPTED);

        Assert.assertEquals(Request.Status.PENDING, oldStatus);
        Mockito.verify(requestDao, Mockito.times(1)).setStatus(requestId, Request.Status.ACCEPTED);
        Mockito.verify(emailService, Mockito.times(1)).sendRequestAcceptedEmail(Mockito.any(String.class), Mockito.any(String.class), Mockito.anyInt(), Mockito.any(String.class), Mockito.anyDouble(), Mockito.any(String.class), Mockito.any(String.class), Mockito.anyInt(), Mockito.anyInt(), Mockito.any(Locale.class));
    }

    @Test
    public void testSetStatusToRejected() {
        int requestId = 1;
        Request request = Mockito.mock(Request.class);
        Pool pool = Mockito.mock(Pool.class);
        Product product = Mockito.mock(Product.class);
        Category category = Mockito.mock(Category.class);
        Location location = Mockito.mock(Location.class);
        User user = Mockito.mock(User.class);

        Mockito.when(user.getEmail()).thenReturn("test@example.com");
        Mockito.when(user.getPreferredLanguage()).thenReturn("en");
        Mockito.when(pool.getId()).thenReturn(1);
        Mockito.when(product.getName()).thenReturn("Test Product");
        Mockito.when(product.getPrice()).thenReturn(100.0);
        Mockito.when(category.getName()).thenReturn("TestCategory");
        Mockito.when(location.getName()).thenReturn("TestLocation");
        Mockito.when(request.getQuantity()).thenReturn(10);
        Mockito.when(pool.getDownPayment()).thenReturn(50);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(request.getStatus()).thenReturn(Request.Status.PENDING);
        Mockito.when(request.getPool()).thenReturn(pool);
        Mockito.when(pool.getProduct()).thenReturn(product);
        Mockito.when(product.getCategory()).thenReturn(category);
        Mockito.when(pool.getLocation()).thenReturn(location);
        Mockito.when(request.getUser()).thenReturn(user);

        Request.Status oldStatus = requestService.setStatus(requestId, Request.Status.REJECTED);

        Assert.assertEquals(Request.Status.PENDING, oldStatus);
        Mockito.verify(requestDao, Mockito.times(1)).setStatus(requestId, Request.Status.REJECTED);
        Mockito.verify(emailService, Mockito.times(1)).sendRequestRejectedEmail(Mockito.any(String.class), Mockito.any(String.class), Mockito.anyInt(), Mockito.any(String.class), Mockito.anyDouble(), Mockito.any(String.class), Mockito.any(String.class), Mockito.anyInt(), Mockito.anyInt(), Mockito.any(Locale.class));
    }

    @Test
    public void testSetStatusToDelivered() {
        int requestId = 1;
        Request request = Mockito.mock(Request.class);
        Pool pool = Mockito.mock(Pool.class);
        Product product = Mockito.mock(Product.class);
        Category category = Mockito.mock(Category.class);
        Location location = Mockito.mock(Location.class);
        User user = Mockito.mock(User.class);

        Mockito.when(user.getEmail()).thenReturn("test@example.com");
        Mockito.when(user.getPreferredLanguage()).thenReturn("en");
        Mockito.when(pool.getId()).thenReturn(1);
        Mockito.when(product.getName()).thenReturn("Test Product");
        Mockito.when(product.getPrice()).thenReturn(100.0);
        Mockito.when(category.getName()).thenReturn("TestCategory");
        Mockito.when(location.getName()).thenReturn("TestLocation");
        Mockito.when(request.getQuantity()).thenReturn(10);
        Mockito.when(pool.getDownPayment()).thenReturn(50);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(request.getStatus()).thenReturn(Request.Status.ACCEPTED);
        Mockito.when(request.getPool()).thenReturn(pool);
        Mockito.when(pool.getProduct()).thenReturn(product);
        Mockito.when(product.getCategory()).thenReturn(category);
        Mockito.when(pool.getLocation()).thenReturn(location);
        Mockito.when(request.getUser()).thenReturn(user);

        Request.Status oldStatus = requestService.setStatus(requestId, Request.Status.DELIVERED);

        Assert.assertEquals(Request.Status.ACCEPTED, oldStatus);
        Mockito.verify(requestDao, Mockito.times(1)).setStatus(requestId, Request.Status.DELIVERED);
        Mockito.verify(emailService, Mockito.times(1)).sendRequestDeliveredEmail(Mockito.any(String.class), Mockito.any(String.class), Mockito.anyInt(), Mockito.any(String.class), Mockito.anyDouble(), Mockito.any(String.class), Mockito.any(String.class), Mockito.anyInt(), Mockito.anyInt(), Mockito.any(Locale.class));
    }

    @Test
    public void testSetStatusToPending() {
        int requestId = 1;
        Request request = Mockito.mock(Request.class);
        Pool pool = Mockito.mock(Pool.class);
        Product product = Mockito.mock(Product.class);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(request.getStatus()).thenReturn(Request.Status.ACCEPTED);
        Mockito.when(request.getPool()).thenReturn(pool);
        Mockito.when(pool.getProduct()).thenReturn(product);

        Request.Status oldStatus = requestService.setStatus(requestId, Request.Status.PENDING);

        Assert.assertEquals(Request.Status.ACCEPTED, oldStatus);
        Mockito.verify(requestDao, Mockito.times(1)).setStatus(requestId, Request.Status.PENDING);
        Mockito.verify(emailService, Mockito.never()).sendRequestAcceptedEmail(Mockito.any(String.class), Mockito.any(String.class), Mockito.anyInt(), Mockito.any(String.class), Mockito.anyDouble(), Mockito.any(String.class), Mockito.any(String.class), Mockito.anyInt(), Mockito.anyInt(), Mockito.any(Locale.class));
    }

    // Tests for edit
    @Test
    public void testEditRequestQuantityOnly() {
        int requestId = 1;
        int newQuantity = 15;
        Request request = Mockito.mock(Request.class);
        Document downPayment = Mockito.mock(Document.class);
        Document finalPayment = Mockito.mock(Document.class);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(request.getDownPayment()).thenReturn(downPayment);
        Mockito.when(request.getFinalPayment()).thenReturn(finalPayment);

        requestService.edit(requestId, newQuantity, null, null, null);

        Mockito.verify(requestDao, Mockito.times(1)).edit(requestId, newQuantity, downPayment, finalPayment);
    }

    @Test
    public void testEditRequestStatusOnly() {
        int requestId = 1;
        String status = "ACCEPTED";
        Request request = Mockito.mock(Request.class);
        Pool pool = Mockito.mock(Pool.class);
        Product product = Mockito.mock(Product.class);
        Category category = Mockito.mock(Category.class);
        Location location = Mockito.mock(Location.class);
        User user = Mockito.mock(User.class);

        Mockito.when(user.getEmail()).thenReturn("test@example.com");
        Mockito.when(user.getPreferredLanguage()).thenReturn("en");
        Mockito.when(pool.getId()).thenReturn(1);
        Mockito.when(product.getName()).thenReturn("Test Product");
        Mockito.when(product.getPrice()).thenReturn(100.0);
        Mockito.when(category.getName()).thenReturn("TestCategory");
        Mockito.when(location.getName()).thenReturn("TestLocation");
        Mockito.when(request.getQuantity()).thenReturn(10);
        Mockito.when(pool.getDownPayment()).thenReturn(50);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(request.getStatus()).thenReturn(Request.Status.PENDING);
        Mockito.when(request.getPool()).thenReturn(pool);
        Mockito.when(pool.getProduct()).thenReturn(product);
        Mockito.when(product.getCategory()).thenReturn(category);
        Mockito.when(pool.getLocation()).thenReturn(location);
        Mockito.when(request.getUser()).thenReturn(user);

        requestService.edit(requestId, null, status, null, null);

        Mockito.verify(requestDao, Mockito.times(1)).setStatus(requestId, Request.Status.ACCEPTED);
    }

    @Test
    public void testEditRequestDownPaymentOnly() {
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

        requestService.edit(requestId, null, null, downPaymentUri, null);

        Mockito.verify(requestDao, Mockito.times(1)).edit(requestId, 10, downPayment, finalPayment);
    }

    @Test
    public void testEditRequestWithPublicDownPayment() {
        int requestId = 1;
        String downPaymentUri = "/api/documents/5";
        Request request = Mockito.mock(Request.class);
        Document downPayment = Mockito.mock(Document.class);

        Mockito.when(requestDao.findById(requestId)).thenReturn(Optional.of(request));
        Mockito.when(documentService.findById(5)).thenReturn(Optional.of(downPayment));
        Mockito.when(downPayment.isPublic()).thenReturn(true);

        Assert.assertThrows(InvalidDocumentVisibilityException.class, () ->
                requestService.edit(requestId, null, null, downPaymentUri, null)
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

}
