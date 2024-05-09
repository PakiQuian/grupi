package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.PoolDao;
import ar.edu.itba.paw.models.Pool;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

@RunWith(MockitoJUnitRunner.class)
public class PoolServiceImplTest {

    private static final int ID = 1;
    private static final int MIN_QUANTITY = 1;
    private static final int PRODUCT_ID = 1;
    private static final int LOCATION_ID = 1;
    private static final boolean ACTIVE = true;

    @InjectMocks
    private PoolServiceImpl poolService;

    @Mock
    private PoolDao mockDao;

    @Test
    public void testCreatePool() {
        Mockito.when(mockDao.create(Mockito.eq(MIN_QUANTITY), Mockito.eq(PRODUCT_ID), Mockito.eq(LOCATION_ID))).thenReturn(new Pool(ID, MIN_QUANTITY, PRODUCT_ID, LOCATION_ID, ACTIVE));

        Pool maybePool = poolService.create(MIN_QUANTITY, PRODUCT_ID, LOCATION_ID);

        Assert.assertNotNull(maybePool);
        Assert.assertEquals(ID, maybePool.getId());
        Assert.assertEquals(MIN_QUANTITY, maybePool.getMinQuantity());
        Assert.assertEquals(PRODUCT_ID, maybePool.getProductId());
        Assert.assertEquals(LOCATION_ID, maybePool.getLocationId());
    }

    @Test
    public void testFindById() {
        Mockito.when(mockDao.findById(Mockito.eq(ID))).thenReturn(Optional.of(new Pool(ID, MIN_QUANTITY, PRODUCT_ID, LOCATION_ID, ACTIVE)));

        Optional<Pool> maybePool = poolService.findById(ID);

        Assert.assertNotNull(maybePool);
        Assert.assertTrue(maybePool.isPresent());
        Assert.assertEquals(ID, maybePool.get().getId());
        Assert.assertEquals(MIN_QUANTITY, maybePool.get().getMinQuantity());
        Assert.assertEquals(PRODUCT_ID, maybePool.get().getProductId());
        Assert.assertEquals(LOCATION_ID, maybePool.get().getLocationId());
    }

    @Test
    public void testFindByIdNotFound() {
        Mockito.when(mockDao.findById(Mockito.eq(ID))).thenReturn(Optional.empty());

        Optional<Pool> maybePool = poolService.findById(ID);

        Assert.assertNotNull(maybePool);
        Assert.assertFalse(maybePool.isPresent());
    }

    @Test
    public void testGetAll() {
        List<Pool> pools = new ArrayList<>();
        pools.add(new Pool(ID, MIN_QUANTITY, PRODUCT_ID, LOCATION_ID, ACTIVE));

        Mockito.when(mockDao.getAll()).thenReturn(pools);

        List<Pool> maybePools = poolService.getAll();

        Assert.assertNotNull(maybePools);
        Assert.assertEquals(1, maybePools.size());
        Assert.assertEquals(ID, maybePools.getFirst().getId());
        Assert.assertEquals(MIN_QUANTITY, maybePools.getFirst().getMinQuantity());
        Assert.assertEquals(PRODUCT_ID, maybePools.getFirst().getProductId());
        Assert.assertEquals(LOCATION_ID, maybePools.getFirst().getLocationId());
    }

    @Test
    public void testGetAllEmpty() {
        List<Pool> pools = new ArrayList<>();

        Mockito.when(mockDao.getAll()).thenReturn(pools);

        List<Pool> maybePools = poolService.getAll();

        Assert.assertNotNull(maybePools);
        Assert.assertTrue(maybePools.isEmpty());
    }

    @Test
    public void testGetAllByProductId() {
        List<Pool> pools = new ArrayList<>();
        pools.add(new Pool(ID, MIN_QUANTITY, PRODUCT_ID, LOCATION_ID, ACTIVE));

        HashMap<String, Object> conditions = new HashMap<>();
        conditions.put("pr.id", PRODUCT_ID);

        Mockito.when(mockDao.filter(Mockito.eq(conditions))).thenReturn(pools);

        List<Pool> maybePools = poolService.filter(conditions);

        Assert.assertNotNull(maybePools);
        Assert.assertEquals(1, maybePools.size());
        Assert.assertEquals(ID, maybePools.getFirst().getId());
        Assert.assertEquals(MIN_QUANTITY, maybePools.getFirst().getMinQuantity());
        Assert.assertEquals(PRODUCT_ID, maybePools.getFirst().getProductId());
        Assert.assertEquals(LOCATION_ID, maybePools.getFirst().getLocationId());
    }

    @Test
    public void testGetAllByProductIdEmpty() {
        List<Pool> pools = new ArrayList<>();

        HashMap<String, Object> conditions = new HashMap<>();
        conditions.put("pr.id", PRODUCT_ID);

        Mockito.when(mockDao.filter(Mockito.eq(conditions))).thenReturn(pools);

        List<Pool> maybePools = poolService.filter(conditions);

        Assert.assertNotNull(maybePools);
        Assert.assertTrue(maybePools.isEmpty());
    }

}
