package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.PoolDao;
import ar.edu.itba.paw.interfaces.exception.PoolNotFoundException;
import ar.edu.itba.paw.interfaces.service.EmailService;
import ar.edu.itba.paw.interfaces.service.RequestService;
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
public class PoolServiceImplTest {

    private static final int POOL_ID = 1;
    private static final int MIN_QUANTITY = 100;
    private static final int DOWN_PAYMENT = 10;
    private static final double PRICE = 150.0;

    @InjectMocks
    private PoolServiceImpl poolService;

    @Mock
    private PoolDao poolDao;

    @Mock
    private RequestService requestService;

    @Mock
    private EmailService emailService;

    private Pool mockPool;
    private Product mockProduct;
    private Location mockLocation;

    @Before
    public void setUp() {
        mockLocation = new Location(1, "Test Location");
        User owner = new User(1, "owner@test.com", "password", "Owner", "Test", mockLocation, false, true, null, null, false, 0, null);
        Company mockCompany = new Company(1, "Company", "Address", "company@test.com", "123456", true, "cbu", 1, owner);
        Category mockCategory = new Category(1, "Category", "icon");
        mockProduct = new Product(1, "Product", "Description", PRICE, 1, mockCompany, mockCategory);
        mockPool = spy(new Pool(POOL_ID, MIN_QUANTITY, Pool.Status.AVAILABLE, DOWN_PAYMENT, PRICE, mockProduct, mockLocation, new Date()));
    }

    @Test
    public void testCreate() {
        when(poolDao.create(anyInt(), anyInt(), anyDouble(), any(Product.class), any(Location.class)))
                .thenReturn(mockPool);

        Pool result = poolService.create(MIN_QUANTITY, DOWN_PAYMENT, mockProduct, mockLocation);

        assertNotNull(result);
        verify(poolDao, times(1)).create(eq(MIN_QUANTITY), eq(DOWN_PAYMENT), eq(PRICE), eq(mockProduct), eq(mockLocation));
    }

    @Test
    public void testCopy() {
        when(poolDao.findById(POOL_ID)).thenReturn(Optional.of(mockPool));
        when(poolDao.create(anyInt(), anyInt(), anyDouble(), any(Product.class), any(Location.class)))
                .thenReturn(mockPool);

        Pool result = poolService.copy(POOL_ID);

        assertNotNull(result);
        verify(poolDao, times(1)).create(eq(MIN_QUANTITY), eq(DOWN_PAYMENT), eq(PRICE), eq(mockProduct), eq(mockLocation));
    }

    @Test(expected = PoolNotFoundException.class)
    public void testCopyPoolNotFound() {
        when(poolDao.findById(POOL_ID)).thenReturn(Optional.empty());

        poolService.copy(POOL_ID);
    }

    @Test
    public void testEdit() {
        poolService.edit(POOL_ID, 200);

        verify(poolDao, times(1)).edit(POOL_ID, 200);
    }

    @Test
    public void testDelete() {
        Set<Request> requests = new HashSet<>();
        Request mockRequest = mock(Request.class);
        when(mockRequest.getId()).thenReturn(1);
        requests.add(mockRequest);

        when(poolDao.findById(POOL_ID)).thenReturn(Optional.of(mockPool));
        when(mockPool.getRequests()).thenReturn(requests);

        poolService.delete(POOL_ID);

        verify(requestService, times(1)).setStatus(1, Request.Status.REJECTED);
        verify(poolDao, times(1)).setStatus(POOL_ID, Pool.Status.CANCELLED);
    }

    @Test(expected = PoolNotFoundException.class)
    public void testDeletePoolNotFound() {
        when(poolDao.findById(POOL_ID)).thenReturn(Optional.empty());

        poolService.delete(POOL_ID);
    }

    @Test
    public void testSetStatusToDelivering() {
        Set<Request> requests = new HashSet<>();
        Request mockRequest = mock(Request.class);
        when(mockRequest.getId()).thenReturn(1);
        User mockUser = mock(User.class);
        when(mockUser.getEmail()).thenReturn("user@test.com");
        when(mockRequest.getUser()).thenReturn(mockUser);
        requests.add(mockRequest);

        when(poolDao.findById(POOL_ID)).thenReturn(Optional.of(mockPool));
        when(mockPool.getRequests()).thenReturn(requests);

        poolService.setStatus(POOL_ID, Pool.Status.DELIVERING);

        verify(poolDao, times(1)).setStatus(POOL_ID, Pool.Status.DELIVERING);
        verify(emailService, times(1)).sendPoolStartsDeliveringEmail(any(Pool.class), any());
    }

    @Test
    public void testSetStatusToFinished() {
        Set<Request> requests = new HashSet<>();
        Request mockRequest = mock(Request.class);
        when(mockRequest.getId()).thenReturn(1);
        User mockUser = mock(User.class);
        when(mockUser.getEmail()).thenReturn("user@test.com");
        when(mockRequest.getUser()).thenReturn(mockUser);
        requests.add(mockRequest);

        when(poolDao.findById(POOL_ID)).thenReturn(Optional.of(mockPool));
        when(mockPool.getRequests()).thenReturn(requests);

        poolService.setStatus(POOL_ID, Pool.Status.FINISHED);

        verify(poolDao, times(1)).setStatus(POOL_ID, Pool.Status.FINISHED);
        verify(emailService, times(1)).sendPoolFinishedEmail(any(Pool.class), any());
    }

    @Test
    public void testSetStatusToCancelled() {
        Set<Request> requests = new HashSet<>();
        Request mockRequest = mock(Request.class);
        when(mockRequest.getId()).thenReturn(1);
        User mockUser = mock(User.class);
        when(mockUser.getEmail()).thenReturn("user@test.com");
        when(mockRequest.getUser()).thenReturn(mockUser);
        requests.add(mockRequest);

        when(poolDao.findById(POOL_ID)).thenReturn(Optional.of(mockPool));
        when(mockPool.getRequests()).thenReturn(requests);

        poolService.setStatus(POOL_ID, Pool.Status.CANCELLED);

        verify(poolDao, times(1)).setStatus(POOL_ID, Pool.Status.CANCELLED);
        verify(emailService, times(1)).sendPoolCancelledEmail(any(Pool.class), any());
    }

    @Test
    public void testSetStatusToPaused() {
        when(poolDao.findById(POOL_ID)).thenReturn(Optional.of(mockPool));

        poolService.setStatus(POOL_ID, Pool.Status.PAUSED);

        verify(poolDao, times(1)).setStatus(POOL_ID, Pool.Status.PAUSED);
        verify(emailService, never()).sendPoolStartsDeliveringEmail(any(), any());
        verify(emailService, never()).sendPoolFinishedEmail(any(), any());
        verify(emailService, never()).sendPoolCancelledEmail(any(), any());
    }

    @Test(expected = PoolNotFoundException.class)
    public void testSetStatusPoolNotFound() {
        when(poolDao.findById(POOL_ID)).thenReturn(Optional.empty());

        poolService.setStatus(POOL_ID, Pool.Status.DELIVERING);
    }

    @Test
    public void testFindById() {
        when(poolDao.findById(POOL_ID)).thenReturn(Optional.of(mockPool));

        Optional<Pool> result = poolService.findById(POOL_ID);

        assertTrue(result.isPresent());
        assertEquals(mockPool, result.get());
    }

    @Test
    public void testGetAll() {
        Paginator<Pool> mockPaginator = new Paginator<>(new ArrayList<>(), 0, 10, 0);
        when(poolDao.getAll(0)).thenReturn(mockPaginator);

        Paginator<Pool> result = poolService.getAll(0);

        assertNotNull(result);
        verify(poolDao, times(1)).getAll(0);
    }

    @Test
    public void testFilter() {
        QueryArguments conditions = new QueryArguments();
        Paginator<Pool> mockPaginator = new Paginator<>(new ArrayList<>(), 0, 10, 0);
        when(poolDao.filter(conditions, 0, "id", false)).thenReturn(mockPaginator);

        Paginator<Pool> result = poolService.filter(conditions, 0, "id", false);

        assertNotNull(result);
        verify(poolDao, times(1)).filter(conditions, 0, "id", false);
    }

    @Test
    public void testFilterWithNegativePage() {
        QueryArguments conditions = new QueryArguments();
        Paginator<Pool> mockPaginator = new Paginator<>(new ArrayList<>(), 0, 10, 0);
        when(poolDao.filter(conditions, 0, "id", false)).thenReturn(mockPaginator);

        poolService.filter(conditions, -1, "id", false);

        verify(poolDao, times(1)).filter(conditions, 0, "id", false);
    }

    @Test
    public void testFilterWithPageSize() {
        QueryArguments conditions = new QueryArguments();
        Paginator<Pool> mockPaginator = new Paginator<>(new ArrayList<>(), 0, 20, 0);
        when(poolDao.filter(conditions, 0, 20, "id", false)).thenReturn(mockPaginator);

        Paginator<Pool> result = poolService.filter(conditions, 0, 20, "id", false);

        assertNotNull(result);
        verify(poolDao, times(1)).filter(conditions, 0, 20, "id", false);
    }

}

