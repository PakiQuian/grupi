package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.RequestDao;
import ar.edu.itba.paw.models.db.Request;
import ar.edu.itba.paw.models.utils.QueryArguments;
import ar.edu.itba.paw.models.utils.QueryCondition;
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

// TODO: reimplementar estos tests
//@RunWith(MockitoJUnitRunner.class)
//public class RequestServiceImplTest {
//
//    private final static int ID = 1;
//    private final static int QUANTITY = 1;
//    private final static int USER_ID = 1;
//    private final static int POOL_ID = 1;
//    private final static int STATUS = 0;
//
//    @InjectMocks
//    private RequestServiceImpl requestService;
//
//    @Mock
//    private RequestDao mockDao;
//
//    @Test
//    public void testCreateRequest() {
//        Mockito.when(mockDao.create(Mockito.eq(QUANTITY), Mockito.eq(USER_ID), Mockito.eq(POOL_ID))).thenReturn(new Request(ID, QUANTITY, USER_ID, POOL_ID, STATUS));
//
//        Request maybeRequest = requestService.create(QUANTITY, USER_ID, POOL_ID);
//
//        Assert.assertNotNull(maybeRequest);
//        Assert.assertEquals(ID, maybeRequest.getId());
//        Assert.assertEquals(QUANTITY, maybeRequest.getQuantity());
//        Assert.assertEquals(USER_ID, maybeRequest.getUserId());
//        Assert.assertEquals(POOL_ID, maybeRequest.getPoolId());
//    }
//
//    @Test
//    public void testFindById() {
//        Mockito.when(mockDao.findById(Mockito.eq(ID))).thenReturn(Optional.of(new Request(ID, QUANTITY, USER_ID, POOL_ID, STATUS)));
//
//        Optional<Request> maybeRequest = requestService.findById(ID);
//
//        Assert.assertNotNull(maybeRequest);
//        Assert.assertTrue(maybeRequest.isPresent());
//        Assert.assertEquals(ID, maybeRequest.get().getId());
//        Assert.assertEquals(QUANTITY, maybeRequest.get().getQuantity());
//        Assert.assertEquals(USER_ID, maybeRequest.get().getUserId());
//        Assert.assertEquals(POOL_ID, maybeRequest.get().getPoolId());
//    }
//
//    @Test
//    public void testFindByIdNotFound() {
//        Mockito.when(mockDao.findById(Mockito.eq(ID))).thenReturn(Optional.empty());
//
//        Optional<Request> maybeRequest = requestService.findById(ID);
//
//        Assert.assertNotNull(maybeRequest);
//        Assert.assertFalse(maybeRequest.isPresent());
//    }
//
//    @Test
//    public void testGetAll() {
//        List<Request> requests = new ArrayList<>();
//        requests.add(new Request(ID, QUANTITY, USER_ID, POOL_ID, STATUS));
//
//        QueryArguments conditions = new QueryArguments();
//        conditions.put("pool_id", POOL_ID, QueryCondition.EQUALS, false);
//
//        Mockito.when(mockDao.filter(Mockito.eq(conditions))).thenReturn(requests);
//
//        List<Request> maybeRequests = requestService.filter(conditions);
//
//        Assert.assertNotNull(maybeRequests);
//        Assert.assertEquals(1, maybeRequests.size());
//        Assert.assertEquals(ID, maybeRequests.getFirst().getId());
//        Assert.assertEquals(QUANTITY, maybeRequests.getFirst().getQuantity());
//        Assert.assertEquals(USER_ID, maybeRequests.getFirst().getUserId());
//        Assert.assertEquals(POOL_ID, maybeRequests.getFirst().getPoolId());
//    }
//
//    @Test
//    public void testGetAllEmpty() {
//        List<Request> requests = new ArrayList<>();
//
//        QueryArguments conditions = new QueryArguments();
//        conditions.put("pool_id", POOL_ID, QueryCondition.EQUALS, false);
//
//        Mockito.when(mockDao.filter(Mockito.eq(conditions))).thenReturn(requests);
//
//        List<Request> maybeRequests = requestService.filter(conditions);
//
//        Assert.assertNotNull(maybeRequests);
//        Assert.assertTrue(maybeRequests.isEmpty());
//    }
//
//}
