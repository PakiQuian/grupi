package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.PoolDao;
import ar.edu.itba.paw.models.db.Pool;
import ar.edu.itba.paw.models.utils.Paginator;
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
//public class PoolServiceImplTest {
//
//    private static final int ID = 1;
//    private static final int MIN_QUANTITY = 1;
//    private static final int PRODUCT_ID = 1;
//    private static final int LOCATION_ID = 1;
//    private static final int STATUS = 0;
//    private static final int PAGE = 0;
//
//    @InjectMocks
//    private PoolServiceImpl poolService;
//
//    @Mock
//    private PoolDao mockDao;
//
//    @Test
//    public void testCreatePool() {
//        Mockito.when(mockDao.create(Mockito.eq(MIN_QUANTITY), Mockito.eq(PRODUCT_ID), Mockito.eq(LOCATION_ID))).thenReturn(new Pool(ID, MIN_QUANTITY, PRODUCT_ID, LOCATION_ID, STATUS));
//
//        Pool maybePool = poolService.create(MIN_QUANTITY, PRODUCT_ID, LOCATION_ID);
//
//        Assert.assertNotNull(maybePool);
//        Assert.assertEquals(ID, maybePool.getId());
//        Assert.assertEquals(MIN_QUANTITY, maybePool.getMinQuantity());
//        Assert.assertEquals(PRODUCT_ID, maybePool.getProductId());
//        Assert.assertEquals(LOCATION_ID, maybePool.getLocationId());
//    }
//
//    @Test
//    public void testFindById() {
//        Mockito.when(mockDao.findById(Mockito.eq(ID))).thenReturn(Optional.of(new Pool(ID, MIN_QUANTITY, PRODUCT_ID, LOCATION_ID, STATUS)));
//
//        Optional<Pool> maybePool = poolService.findById(ID);
//
//        Assert.assertNotNull(maybePool);
//        Assert.assertTrue(maybePool.isPresent());
//        Assert.assertEquals(ID, maybePool.get().getId());
//        Assert.assertEquals(MIN_QUANTITY, maybePool.get().getMinQuantity());
//        Assert.assertEquals(PRODUCT_ID, maybePool.get().getProductId());
//        Assert.assertEquals(LOCATION_ID, maybePool.get().getLocationId());
//    }
//
//    @Test
//    public void testFindByIdNotFound() {
//        Mockito.when(mockDao.findById(Mockito.eq(ID))).thenReturn(Optional.empty());
//
//        Optional<Pool> maybePool = poolService.findById(ID);
//
//        Assert.assertNotNull(maybePool);
//        Assert.assertFalse(maybePool.isPresent());
//    }
//
//    @Test
//    public void testGetAll() {
//        List<Pool> pools = new ArrayList<>();
//        pools.add(new Pool(ID, MIN_QUANTITY, PRODUCT_ID, LOCATION_ID, STATUS));
//
//        Paginator<Pool> paginator = new Paginator<>(pools, 0, 1, 1);
//
//        Mockito.when(mockDao.getAll(Mockito.eq(PAGE))).thenReturn(paginator);
//
//        Paginator<Pool> maybePools = poolService.getAll(PAGE);
//
//        Assert.assertNotNull(maybePools);
//        Assert.assertEquals(1, maybePools.getList().size());
//        Assert.assertEquals(ID, maybePools.getList().getFirst().getId());
//        Assert.assertEquals(MIN_QUANTITY, maybePools.getList().getFirst().getMinQuantity());
//        Assert.assertEquals(PRODUCT_ID, maybePools.getList().getFirst().getProductId());
//        Assert.assertEquals(LOCATION_ID, maybePools.getList().getFirst().getLocationId());
//    }
//
//    @Test
//    public void testGetAllEmpty() {
//        List<Pool> pools = new ArrayList<>();
//
//        Paginator<Pool> paginator = new Paginator<>(pools, 0, 1, 0);
//
//        Mockito.when(mockDao.getAll(Mockito.eq(PAGE))).thenReturn(paginator);
//
//        Paginator<Pool> maybePools = poolService.getAll(PAGE);
//
//        Assert.assertNotNull(maybePools);
//        Assert.assertTrue(maybePools.getList().isEmpty());
//    }
//
//    @Test
//    public void testGetAllByProductId() {
//        List<Pool> pools = new ArrayList<>();
//        pools.add(new Pool(ID, MIN_QUANTITY, PRODUCT_ID, LOCATION_ID, STATUS));
//
//        Paginator<Pool> paginator = new Paginator<>(pools, 0, 1, 1);
//
//        QueryArguments conditions = new QueryArguments();
//        conditions.put("pr.id", PRODUCT_ID, QueryCondition.EQUALS, false);
//
//        Mockito.when(mockDao.filter(Mockito.eq(conditions), Mockito.eq(PAGE))).thenReturn(paginator);
//
//        Paginator<Pool> maybePools = poolService.filter(conditions, PAGE);
//
//        Assert.assertNotNull(maybePools);
//        Assert.assertEquals(1, maybePools.getList().size());
//        Assert.assertEquals(ID, maybePools.getList().getFirst().getId());
//        Assert.assertEquals(MIN_QUANTITY, maybePools.getList().getFirst().getMinQuantity());
//        Assert.assertEquals(PRODUCT_ID, maybePools.getList().getFirst().getProductId());
//        Assert.assertEquals(LOCATION_ID, maybePools.getList().getFirst().getLocationId());
//    }
//
//    @Test
//    public void testGetAllByProductIdEmpty() {
//        List<Pool> pools = new ArrayList<>();
//
//        Paginator<Pool> paginator = new Paginator<>(pools, 0, 1, 0);
//
//        QueryArguments conditions = new QueryArguments();
//        conditions.put("pr.id", PRODUCT_ID, QueryCondition.EQUALS, false);
//
//        Mockito.when(mockDao.filter(Mockito.eq(conditions), Mockito.eq(PAGE))).thenReturn(paginator);
//
//        Paginator<Pool> maybePools = poolService.filter(conditions, PAGE);
//
//        Assert.assertNotNull(maybePools);
//        Assert.assertTrue(maybePools.getList().isEmpty());
//    }
//
//}
