package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.RequestDao;
import ar.edu.itba.paw.interfaces.exception.RequestNotFoundException;
import ar.edu.itba.paw.interfaces.service.DocumentService;
import ar.edu.itba.paw.interfaces.service.EmailService;
import ar.edu.itba.paw.models.db.*;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class RequestServiceImplTest {

    private static final int REQUEST_ID = 1;
    private static final int QUANTITY = 10;
    private static final int DOCUMENT_ID = 1;

    @InjectMocks
    private RequestServiceImpl requestService;

    @Mock
    private RequestDao requestDao;

    @Mock
    private DocumentService documentService;

    @Mock
    private EmailService emailService;

    private Request mockRequest;
    private User mockUser;
    private Pool mockPool;

    @Before
    public void setUp() {
        Location location = new Location(1, "Test Location");
        mockUser = new User(1, "user@test.com", "password", "User", "Test", location, false, true, null, null, false, 0, null);
        User owner = new User(2, "owner@test.com", "password", "Owner", "Test", location, false, true, null, null, false, 0, null);
        Company mockCompany = new Company(1, "Company", "Address", "company@test.com", "123456", true, "cbu", 1, owner);
        Category mockCategory = new Category(1, "Category", "icon");
        Product mockProduct = new Product(1, "Product", "Description", 100.0, 1, mockCompany, mockCategory);
        mockPool = spy(new Pool(1, 100, Pool.Status.AVAILABLE, 10, 100.0, mockProduct, location, new Date()));
        mockRequest = spy(new Request(REQUEST_ID, QUANTITY, Request.Status.PENDING, mockUser, mockPool));
    }

    @Test
    public void testCreate() {
        when(requestDao.create(anyInt(), any(User.class), any(Pool.class)))
                .thenReturn(mockRequest);

        Request result = requestService.create(QUANTITY, mockUser, mockPool);

        assertNotNull(result);
        verify(requestDao, times(1)).create(eq(QUANTITY), eq(mockUser), eq(mockPool));
        verify(emailService, times(1)).sendRequestMadeEmail(any(Request.class), any());
    }

    @Test
    public void testEdit() {
        when(requestDao.findById(REQUEST_ID)).thenReturn(Optional.of(mockRequest));
        when(mockRequest.getDownPaymentDocumentId()).thenReturn(null);
        when(mockRequest.getFinalPaymentDocumentId()).thenReturn(null);

        Request result = requestService.edit(REQUEST_ID, 20);

        assertNotNull(result);
        verify(requestDao, times(1)).edit(eq(REQUEST_ID), eq(20), isNull(), isNull());
    }

    @Test(expected = RequestNotFoundException.class)
    public void testEditRequestNotFound() {
        when(requestDao.findById(REQUEST_ID)).thenReturn(Optional.empty());

        requestService.edit(REQUEST_ID, QUANTITY);
    }

    @Test
    public void testUploadDownPaymentReceipt() {
        when(requestDao.findById(REQUEST_ID)).thenReturn(Optional.of(mockRequest));
        when(mockRequest.getQuantity()).thenReturn(QUANTITY);
        when(mockRequest.getFinalPaymentDocumentId()).thenReturn(null);

        Request result = requestService.uploadDownPaymentReceipt(REQUEST_ID, DOCUMENT_ID);

        assertNotNull(result);
        verify(requestDao, times(1)).edit(eq(REQUEST_ID), eq(QUANTITY), eq(DOCUMENT_ID), isNull());
    }

    @Test(expected = RequestNotFoundException.class)
    public void testUploadDownPaymentReceiptRequestNotFound() {
        when(requestDao.findById(REQUEST_ID)).thenReturn(Optional.empty());

        requestService.uploadDownPaymentReceipt(REQUEST_ID, DOCUMENT_ID);
    }

    @Test
    public void testUploadFinalPaymentReceipt() {
        when(requestDao.findById(REQUEST_ID)).thenReturn(Optional.of(mockRequest));
        when(mockRequest.getQuantity()).thenReturn(QUANTITY);
        when(mockRequest.getDownPaymentDocumentId()).thenReturn(DOCUMENT_ID);

        Request result = requestService.uploadFinalPaymentReceipt(REQUEST_ID, DOCUMENT_ID);

        assertNotNull(result);
        verify(requestDao, times(1)).edit(eq(REQUEST_ID), eq(QUANTITY), eq(DOCUMENT_ID), eq(DOCUMENT_ID));
    }

    @Test
    public void testDelete() {
        when(requestDao.findById(REQUEST_ID)).thenReturn(Optional.of(mockRequest));

        requestService.delete(REQUEST_ID);

        verify(requestDao, times(1)).delete(REQUEST_ID);
        verify(emailService, times(1)).sendRequestDeletedEmail(any(Request.class), any());
    }

    @Test(expected = RequestNotFoundException.class)
    public void testDeleteRequestNotFound() {
        when(requestDao.findById(REQUEST_ID)).thenReturn(Optional.empty());

        requestService.delete(REQUEST_ID);
    }

    @Test
    public void testSetStatusToAccepted() {
        Set<Request> requests = new HashSet<>();
        when(mockRequest.getStatus()).thenReturn(Request.Status.PENDING);
        when(mockRequest.getPool()).thenReturn(mockPool);
        when(mockPool.getRequests()).thenReturn(requests);

        when(requestDao.findById(REQUEST_ID)).thenReturn(Optional.of(mockRequest));

        Request.Status oldStatus = requestService.setStatus(REQUEST_ID, Request.Status.ACCEPTED);

        assertEquals(Request.Status.PENDING, oldStatus);
        verify(requestDao, times(1)).setStatus(REQUEST_ID, Request.Status.ACCEPTED);
        verify(emailService, times(1)).sendRequestAcceptedEmail(any(Request.class), any());
    }

    @Test
    public void testSetStatusToRejected() {
        when(mockRequest.getStatus()).thenReturn(Request.Status.PENDING);
        when(requestDao.findById(REQUEST_ID)).thenReturn(Optional.of(mockRequest));

        Request.Status oldStatus = requestService.setStatus(REQUEST_ID, Request.Status.REJECTED);

        assertEquals(Request.Status.PENDING, oldStatus);
        verify(requestDao, times(1)).setStatus(REQUEST_ID, Request.Status.REJECTED);
        verify(emailService, times(1)).sendRequestRejectedEmail(any(Request.class), any());
    }

    @Test
    public void testSetStatusToDelivered() {
        when(mockRequest.getStatus()).thenReturn(Request.Status.ACCEPTED);
        when(requestDao.findById(REQUEST_ID)).thenReturn(Optional.of(mockRequest));

        Request.Status oldStatus = requestService.setStatus(REQUEST_ID, Request.Status.DELIVERED);

        assertEquals(Request.Status.ACCEPTED, oldStatus);
        verify(requestDao, times(1)).setStatus(REQUEST_ID, Request.Status.DELIVERED);
        verify(emailService, times(1)).sendRequestDeliveredEmail(any(Request.class), any());
    }

    @Test(expected = RequestNotFoundException.class)
    public void testSetStatusRequestNotFound() {
        when(requestDao.findById(REQUEST_ID)).thenReturn(Optional.empty());

        requestService.setStatus(REQUEST_ID, Request.Status.ACCEPTED);
    }

    @Test
    public void testFindById() {
        when(requestDao.findById(REQUEST_ID)).thenReturn(Optional.of(mockRequest));

        Optional<Request> result = requestService.findById(REQUEST_ID);

        assertTrue(result.isPresent());
        assertEquals(mockRequest, result.get());
    }

    @Test
    public void testFindByUserAndPool() {
        when(requestDao.findByUserAndPool(1, 1)).thenReturn(Optional.of(mockRequest));

        Optional<Request> result = requestService.findByUserAndPool(1, 1);

        assertTrue(result.isPresent());
        assertEquals(mockRequest, result.get());
    }

    @Test
    public void testFilter() {
        QueryArguments conditions = new QueryArguments();
        Paginator<Request> mockPaginator = new Paginator<>(new ArrayList<>(), 0, 10, 0);
        when(requestDao.filter(conditions, 0, "id", false)).thenReturn(mockPaginator);

        Paginator<Request> result = requestService.filter(conditions, 0, "id", false);

        assertNotNull(result);
        verify(requestDao, times(1)).filter(conditions, 0, "id", false);
    }

}

