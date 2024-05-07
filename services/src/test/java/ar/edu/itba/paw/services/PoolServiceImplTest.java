package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.PoolDao;
import ar.edu.itba.paw.models.Pool;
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
public class PoolServiceImplTest {

    private static final int ID = 1;
    private static final int MIN_QUANTITY = 1;
    private static final int PRODUCT_ID = 1;
    private static final boolean ACTIVE = true;
    private static int REQUESTS_COUNT = 0;

    @InjectMocks
    private PoolServiceImpl poolService = new PoolServiceImpl();

    @Mock
    private PoolDao mockDao;

    @Test
    public void testCreatePool() {
        Mockito.when(mockDao.create(Mockito.eq(MIN_QUANTITY), Mockito.eq(PRODUCT_ID))).thenReturn(new Pool(ID, MIN_QUANTITY, PRODUCT_ID, ACTIVE, REQUESTS_COUNT));

        Pool maybePool = poolService.create(MIN_QUANTITY, PRODUCT_ID);

        Assert.assertNotNull(maybePool);
        Assert.assertEquals(ID, maybePool.getId());
        Assert.assertEquals(MIN_QUANTITY, maybePool.getMinQuantity());
        Assert.assertEquals(PRODUCT_ID, maybePool.getProductId());
    }

    @Test
    public void testFindById() {
        Mockito.when(mockDao.findById(Mockito.eq(ID))).thenReturn(Optional.of(new Pool(ID, MIN_QUANTITY, PRODUCT_ID, ACTIVE, REQUESTS_COUNT)));

        Optional<Pool> maybePool = poolService.findById(ID);

        Assert.assertNotNull(maybePool);
        Assert.assertTrue(maybePool.isPresent());
        Assert.assertEquals(ID, maybePool.get().getId());
        Assert.assertEquals(MIN_QUANTITY, maybePool.get().getMinQuantity());
        Assert.assertEquals(PRODUCT_ID, maybePool.get().getProductId());
    }

    @Test
    public void testFindByIdNotFound() {
        Mockito.when(mockDao.findById(Mockito.eq(ID))).thenReturn(Optional.empty());

        Optional<Pool> maybePool = poolService.findById(ID);

        Assert.assertNotNull(maybePool);
        Assert.assertFalse(maybePool.isPresent());
    }

    @Test
    public void testGetPools() {
        List<Pool> pools = new ArrayList<>();
        pools.add(new Pool(ID, MIN_QUANTITY, PRODUCT_ID, ACTIVE, REQUESTS_COUNT));

        Mockito.when(mockDao.getPools()).thenReturn(pools);

        List<Pool> maybePools = poolService.getPools();

        Assert.assertNotNull(maybePools);
        Assert.assertEquals(1, maybePools.size());
        Assert.assertEquals(ID, maybePools.getFirst().getId());
        Assert.assertEquals(MIN_QUANTITY, maybePools.getFirst().getMinQuantity());
        Assert.assertEquals(PRODUCT_ID, maybePools.getFirst().getProductId());
    }

    @Test
    public void testGetPoolsEmpty() {
        List<Pool> pools = new ArrayList<>();

        Mockito.when(mockDao.getPools()).thenReturn(pools);

        List<Pool> maybePools = poolService.getPools();

        Assert.assertNotNull(maybePools);
        Assert.assertTrue(maybePools.isEmpty());
    }

    @Test
    public void testGetPoolsByProductId() {
        List<Pool> pools = new ArrayList<>();
        pools.add(new Pool(ID, MIN_QUANTITY, PRODUCT_ID, ACTIVE, REQUESTS_COUNT));

        Mockito.when(mockDao.getPools(Mockito.eq(PRODUCT_ID))).thenReturn(pools);

        List<Pool> maybePools = poolService.getPools(PRODUCT_ID);

        Assert.assertNotNull(maybePools);
        Assert.assertEquals(1, maybePools.size());
        Assert.assertEquals(ID, maybePools.getFirst().getId());
        Assert.assertEquals(MIN_QUANTITY, maybePools.getFirst().getMinQuantity());
        Assert.assertEquals(PRODUCT_ID, maybePools.getFirst().getProductId());
    }

    @Test
    public void testGetPoolsByProductIdEmpty() {
        List<Pool> pools = new ArrayList<>();

        Mockito.when(mockDao.getPools(Mockito.eq(PRODUCT_ID))).thenReturn(pools);

        List<Pool> maybePools = poolService.getPools(PRODUCT_ID);

        Assert.assertNotNull(maybePools);
        Assert.assertTrue(maybePools.isEmpty());
    }
}
