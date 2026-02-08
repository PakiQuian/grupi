package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.PoolDao;
import ar.edu.itba.paw.interfaces.exception.InvalidPoolStatusException;
import ar.edu.itba.paw.interfaces.exception.LocationNotFoundException;
import ar.edu.itba.paw.interfaces.exception.PoolNotFoundException;
import ar.edu.itba.paw.interfaces.exception.ProductNotFoundException;
import ar.edu.itba.paw.interfaces.service.LocationService;
import ar.edu.itba.paw.interfaces.service.ProductService;
import ar.edu.itba.paw.interfaces.service.RequestService;
import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.Pool;
import ar.edu.itba.paw.models.db.Product;
import ar.edu.itba.paw.models.db.Request;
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
public class PoolServiceImplTest {

    @Mock
    private PoolDao poolDao;

    @Mock
    private ProductService productService;

    @Mock
    private LocationService locationService;

    @Mock
    private RequestService requestService;

    @InjectMocks
    private PoolServiceImpl poolService;

    // Tests for create
    @Test
    public void testCreatePoolSuccessfully() {
        int minQuantity = 10;
        int downPayment = 5000;
        String productUri = "/api/products/1";
        String locationUri = "/api/locations/2";
        Product product = Mockito.mock(Product.class);
        Location location = Mockito.mock(Location.class);
        Pool pool = Mockito.mock(Pool.class);

        Mockito.when(product.getPrice()).thenReturn(10000.0);
        Mockito.when(productService.findById(1)).thenReturn(Optional.of(product));
        Mockito.when(locationService.findById(2)).thenReturn(Optional.of(location));
        Mockito.when(poolDao.create(minQuantity, downPayment, 10000, product, location)).thenReturn(pool);

        Pool result = poolService.create(minQuantity, downPayment, productUri, locationUri);

        Assert.assertNotNull(result);
        Assert.assertEquals(pool, result);
        Mockito.verify(productService, Mockito.times(1)).findById(1);
        Mockito.verify(locationService, Mockito.times(1)).findById(2);
        Mockito.verify(poolDao, Mockito.times(1)).create(minQuantity, downPayment, 10000, product, location);
    }

    @Test
    public void testCreatePoolWithNonExistentProduct() {
        int minQuantity = 10;
        int downPayment = 5000;
        String productUri = "/api/products/999";
        String locationUri = "/api/locations/2";

        Mockito.when(productService.findById(999)).thenReturn(Optional.empty());

        Assert.assertThrows(ProductNotFoundException.class, () ->
                poolService.create(minQuantity, downPayment, productUri, locationUri)
        );
        Mockito.verify(productService, Mockito.times(1)).findById(999);
        Mockito.verify(poolDao, Mockito.never()).create(Mockito.anyInt(), Mockito.anyInt(), Mockito.anyInt(), Mockito.any(), Mockito.any());
    }

    @Test
    public void testCreatePoolWithNonExistentLocation() {
        int minQuantity = 10;
        int downPayment = 5000;
        String productUri = "/api/products/1";
        String locationUri = "/api/locations/999";
        Product product = Mockito.mock(Product.class);

        Mockito.when(productService.findById(1)).thenReturn(Optional.of(product));
        Mockito.when(locationService.findById(999)).thenReturn(Optional.empty());

        Assert.assertThrows(LocationNotFoundException.class, () ->
                poolService.create(minQuantity, downPayment, productUri, locationUri)
        );
        Mockito.verify(locationService, Mockito.times(1)).findById(999);
        Mockito.verify(poolDao, Mockito.never()).create(Mockito.anyInt(), Mockito.anyInt(), Mockito.anyInt(), Mockito.any(), Mockito.any());
    }

    // Tests for edit
    @Test
    public void testEditPoolMinQuantityOnly() {
        int poolId = 1;
        int newMinQuantity = 20;

        Mockito.doNothing().when(poolDao).edit(poolId, newMinQuantity);

        poolService.edit(poolId, newMinQuantity, null);

        Mockito.verify(poolDao, Mockito.times(1)).edit(poolId, newMinQuantity);
    }

    @Test
    public void testEditPoolStatusOnly() {
        int poolId = 1;
        String statusStr = "PAUSED";
        Pool pool = Mockito.mock(Pool.class);
        Product product = Mockito.mock(Product.class);

        Mockito.when(poolDao.findById(poolId)).thenReturn(Optional.of(pool));
        Mockito.when(pool.getProduct()).thenReturn(product);

        poolService.edit(poolId, null, statusStr);

        Mockito.verify(poolDao, Mockito.times(1)).setStatus(poolId, Pool.Status.PAUSED);
    }

    @Test
    public void testEditPoolBothMinQuantityAndStatus() {
        int poolId = 1;
        int newMinQuantity = 15;
        String statusStr = "AVAILABLE";
        Pool pool = Mockito.mock(Pool.class);
        Product product = Mockito.mock(Product.class);

        Mockito.when(poolDao.findById(poolId)).thenReturn(Optional.of(pool));
        Mockito.when(pool.getProduct()).thenReturn(product);

        poolService.edit(poolId, newMinQuantity, statusStr);

        Mockito.verify(poolDao, Mockito.times(1)).edit(poolId, newMinQuantity);
        Mockito.verify(poolDao, Mockito.times(1)).setStatus(poolId, Pool.Status.AVAILABLE);
    }

    @Test
    public void testEditPoolWithInvalidStatus() {
        int poolId = 1;
        String statusStr = "INVALID_STATUS";

        Assert.assertThrows(InvalidPoolStatusException.class, () ->
                poolService.edit(poolId, null, statusStr)
        );
    }

    @Test
    public void testEditPoolWithNullParameters() {
        int poolId = 1;

        poolService.edit(poolId, null, null);

        Mockito.verify(poolDao, Mockito.never()).edit(Mockito.anyInt(), Mockito.anyInt());
        Mockito.verify(poolDao, Mockito.never()).setStatus(Mockito.anyInt(), Mockito.any());
    }

    // Tests for delete
    @Test
    public void testDeletePoolSuccessfully() {
        int poolId = 1;
        Pool pool = Mockito.mock(Pool.class);
        Request request1 = Mockito.mock(Request.class);
        Request request2 = Mockito.mock(Request.class);
        Set<Request> requests = new HashSet<>(Arrays.asList(request1, request2));

        Mockito.when(request1.getId()).thenReturn(1);
        Mockito.when(request2.getId()).thenReturn(2);
        Mockito.when(poolDao.findById(poolId)).thenReturn(Optional.of(pool));
        Mockito.when(pool.getStatus()).thenReturn(Pool.Status.AVAILABLE);
        Mockito.when(pool.getRequests()).thenReturn(requests);
        Mockito.when(requestService.setStatus(Mockito.anyInt(), Mockito.eq(Request.Status.REJECTED))).thenReturn(Request.Status.REJECTED);
        Mockito.doNothing().when(poolDao).setStatus(poolId, Pool.Status.CANCELLED);

        poolService.delete(poolId);

        Mockito.verify(poolDao, Mockito.times(1)).findById(poolId);
        Mockito.verify(requestService, Mockito.times(2)).setStatus(Mockito.anyInt(), Mockito.eq(Request.Status.REJECTED));
        Mockito.verify(poolDao, Mockito.times(1)).setStatus(poolId, Pool.Status.CANCELLED);
    }

    @Test
    public void testDeleteNonExistentPool() {
        int poolId = 999;
        Mockito.when(poolDao.findById(poolId)).thenReturn(Optional.empty());

        Assert.assertThrows(PoolNotFoundException.class, () ->
                poolService.delete(poolId)
        );
        Mockito.verify(poolDao, Mockito.times(1)).findById(poolId);
    }

    // Tests for findById
    @Test
    public void testFindByIdExists() {
        int poolId = 1;
        Pool pool = Mockito.mock(Pool.class);
        Mockito.when(poolDao.findById(poolId)).thenReturn(Optional.of(pool));

        Optional<Pool> result = poolService.findById(poolId);

        Assert.assertTrue(result.isPresent());
        Assert.assertEquals(pool, result.get());
        Mockito.verify(poolDao, Mockito.times(1)).findById(poolId);
    }

    @Test
    public void testFindByIdNotExists() {
        int poolId = 999;
        Mockito.when(poolDao.findById(poolId)).thenReturn(Optional.empty());

        Optional<Pool> result = poolService.findById(poolId);

        Assert.assertFalse(result.isPresent());
        Mockito.verify(poolDao, Mockito.times(1)).findById(poolId);
    }

    // Tests for filter
    @Test
    public void testFilterWithAllParameters() {
        Integer productId = 1;
        String search = "test";
        String statusStr = "AVAILABLE";
        Integer companyId = 2;
        Double priceMin = 100.0;
        Double priceMax = 1000.0;
        Integer locationId = 3;
        Integer categoryId = 4;
        int page = 0;
        String orderBy = "price";
        boolean desc = false;
        Pool pool = Mockito.mock(Pool.class);
        Paginator<Pool> paginator = new Paginator<>(Collections.singletonList(pool), page, 12, 1);

        Mockito.when(poolDao.filter(productId, search, statusStr, companyId, priceMin, priceMax, locationId, categoryId, page, orderBy, desc))
                .thenReturn(paginator);

        Paginator<Pool> result = poolService.filter(productId, search, statusStr, companyId, priceMin, priceMax, locationId, categoryId, page, orderBy, desc);

        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.getList().size());
        Assert.assertEquals(pool, result.getList().getFirst());
        Mockito.verify(poolDao, Mockito.times(1)).filter(productId, search, statusStr, companyId, priceMin, priceMax, locationId, categoryId, page, orderBy, desc);
    }

    @Test
    public void testFilterWithNullParameters() {
        int page = 0;
        Paginator<Pool> paginator = new Paginator<>();

        Mockito.when(poolDao.filter(null, null, null, null, null, null, null, null, page, null, true))
                .thenReturn(paginator);

        Paginator<Pool> result = poolService.filter(null, null, null, null, null, null, null, null, page, null, true);

        Assert.assertNotNull(result);
        Assert.assertEquals(0, result.getList().size());
        Mockito.verify(poolDao, Mockito.times(1)).filter(null, null, null, null, null, null, null, null, page, null, true);
    }

    @Test
    public void testFilterWithNegativePage() {
        int page = -5;
        Paginator<Pool> paginator = new Paginator<>();

        Mockito.when(poolDao.filter(null, null, null, null, null, null, null, null, 0, null, true))
                .thenReturn(paginator);

        Paginator<Pool> result = poolService.filter(null, null, null, null, null, null, null, null, page, null, true);

        Assert.assertNotNull(result);
        Mockito.verify(poolDao, Mockito.times(1)).filter(null, null, null, null, null, null, null, null, 0, null, true);
    }

}
