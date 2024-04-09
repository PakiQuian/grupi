package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.RequestDao;
import ar.edu.itba.paw.models.Pool;
import ar.edu.itba.paw.models.Request;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RunWith(MockitoJUnitRunner.class)
public class RequestServiceImplTest {

    private final static long ID = 1;
    private final static long QUANTITY = 1;
    private final static long CUSTOMER_ID = 1;
    private final static long POOL_ID = 1;

    @InjectMocks
    private RequestServiceImpl requestService = new RequestServiceImpl();

    @Mock
    private RequestDao mockDao;

    @Test
    public void testCreateRequest() {
        Mockito.when(mockDao.create(Mockito.eq(QUANTITY), Mockito.eq(CUSTOMER_ID), Mockito.eq(POOL_ID))).thenReturn(new Request(ID, QUANTITY, CUSTOMER_ID, POOL_ID));

        Request maybeRequest = requestService.create(QUANTITY, CUSTOMER_ID, POOL_ID);

        Assert.assertNotNull(maybeRequest);
        Assert.assertEquals(ID, maybeRequest.getId());
        Assert.assertEquals(QUANTITY, maybeRequest.getQuantity());
        Assert.assertEquals(CUSTOMER_ID, maybeRequest.getCustomerId());
        Assert.assertEquals(POOL_ID, maybeRequest.getPoolId());
    }

    @Test
    public void testFindById() {
        Mockito.when(mockDao.findById(Mockito.eq(ID))).thenReturn(Optional.of(new Request(ID, QUANTITY, CUSTOMER_ID, POOL_ID)));

        Optional<Request> maybeRequest = requestService.findById(ID);

        Assert.assertNotNull(maybeRequest);
        Assert.assertTrue(maybeRequest.isPresent());
        Assert.assertEquals(ID, maybeRequest.get().getId());
        Assert.assertEquals(QUANTITY, maybeRequest.get().getQuantity());
        Assert.assertEquals(CUSTOMER_ID, maybeRequest.get().getCustomerId());
        Assert.assertEquals(POOL_ID, maybeRequest.get().getPoolId());
    }

    @Test
    public void testFindByIdNotFound() {
        Mockito.when(mockDao.findById(Mockito.eq(ID))).thenReturn(Optional.empty());

        Optional<Request> maybeRequest = requestService.findById(ID);

        Assert.assertNotNull(maybeRequest);
        Assert.assertFalse(maybeRequest.isPresent());
    }

    @Test
    public void testGetRequests() {
        List<Request> requests = new ArrayList<>();
        requests.add(new Request(ID, QUANTITY, CUSTOMER_ID, POOL_ID));

        Mockito.when(mockDao.getRequests(Mockito.eq(POOL_ID))).thenReturn(requests);

        List<Request> maybeRequests = requestService.getRequests(POOL_ID);

        Assert.assertNotNull(maybeRequests);
        Assert.assertEquals(1, maybeRequests.size());
        Assert.assertEquals(ID, maybeRequests.get(0).getId());
        Assert.assertEquals(QUANTITY, maybeRequests.get(0).getQuantity());
        Assert.assertEquals(CUSTOMER_ID, maybeRequests.get(0).getCustomerId());
        Assert.assertEquals(POOL_ID, maybeRequests.get(0).getPoolId());
    }

    @Test
    public void testGetRequestsEmpty() {
        List<Request> requests = new ArrayList<>();

        Mockito.when(mockDao.getRequests(Mockito.eq(POOL_ID))).thenReturn(requests);

        List<Request> maybeRequests = requestService.getRequests(POOL_ID);

        Assert.assertNotNull(maybeRequests);
        Assert.assertTrue(maybeRequests.isEmpty());
    }

}
