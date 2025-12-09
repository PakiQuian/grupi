package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.ProductDao;
import ar.edu.itba.paw.interfaces.exception.ProductNotFoundException;
import ar.edu.itba.paw.interfaces.service.DocumentService;
import ar.edu.itba.paw.interfaces.service.EmailService;
import ar.edu.itba.paw.interfaces.service.PoolService;
import ar.edu.itba.paw.models.db.*;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class ProductServiceImplTest {

    private static final int PRODUCT_ID = 1;
    private static final int DOCUMENT_ID = 1;
    private static final String PRODUCT_NAME = "Test Product";
    private static final String DESCRIPTION = "Test Description";
    private static final double PRICE = 100.0;

    @InjectMocks
    private ProductServiceImpl productService;

    @Mock
    private ProductDao productDao;

    @Mock
    private PoolService poolService;

    @Mock
    private DocumentService documentService;

    @Mock
    private EmailService emailService;

    private Product mockProduct;
    private Document mockDocument;
    private Company mockCompany;
    private Category mockCategory;

    @Before
    public void setUp() {
        Location location = new Location(1, "Test Location");
        User owner = new User(1, "owner@test.com", "password", "Owner", "Test", location, false, true, null, null, false, 0, null);
        mockCompany = new Company(1, "Company", "Address", "company@test.com", "123456", true, "cbu", 1, owner);
        mockCategory = new Category(1, "Category", "icon");
        mockDocument = spy(new Document("image.png", "image/png", new byte[]{1, 2, 3}, true));
        when(mockDocument.getId()).thenReturn(DOCUMENT_ID);
        mockProduct = spy(new Product(PRODUCT_ID, PRODUCT_NAME, DESCRIPTION, PRICE, DOCUMENT_ID, mockCompany, mockCategory));
    }

    @Test
    public void testCreate() {
        when(productDao.create(anyString(), anyString(), anyDouble(), anyInt(), any(Company.class), any(Category.class)))
                .thenReturn(mockProduct);

        Product result = productService.create(PRODUCT_NAME, DESCRIPTION, PRICE, mockDocument, mockCompany, mockCategory);

        assertNotNull(result);
        verify(productDao, times(1)).create(eq(PRODUCT_NAME), eq(DESCRIPTION), eq(PRICE), eq(DOCUMENT_ID), eq(mockCompany), eq(mockCategory));
    }

    @Test
    public void testEdit() {
        when(productDao.findById(PRODUCT_ID)).thenReturn(Optional.of(mockProduct));

        productService.edit(PRODUCT_ID, "New Name", "New Description", 200.0, mockDocument, mockCategory);

        verify(productDao, times(1)).edit(eq(PRODUCT_ID), eq("New Name"), eq("New Description"), eq(200.0), eq(DOCUMENT_ID), eq(mockCategory));
    }

    @Test
    public void testEditWithNullDocument() {
        when(productDao.findById(PRODUCT_ID)).thenReturn(Optional.of(mockProduct));
        when(mockProduct.getDocumentId()).thenReturn(DOCUMENT_ID);

        productService.edit(PRODUCT_ID, "New Name", "New Description", 200.0, null, mockCategory);

        verify(productDao, times(1)).edit(eq(PRODUCT_ID), eq("New Name"), eq("New Description"), eq(200.0), eq(DOCUMENT_ID), eq(mockCategory));
    }

    @Test(expected = ProductNotFoundException.class)
    public void testEditProductNotFound() {
        when(productDao.findById(PRODUCT_ID)).thenReturn(Optional.empty());

        productService.edit(PRODUCT_ID, PRODUCT_NAME, DESCRIPTION, PRICE, mockDocument, mockCategory);
    }

    @Test
    public void testDelete() {
        Set<Pool> pools = new HashSet<>();
        Pool mockPool = mock(Pool.class);
        when(mockPool.getId()).thenReturn(1);
        pools.add(mockPool);

        when(productDao.findById(PRODUCT_ID)).thenReturn(Optional.of(mockProduct));
        when(mockProduct.getPools()).thenReturn(pools);

        productService.delete(PRODUCT_ID);

        verify(poolService, times(1)).delete(1);
        verify(productDao, times(1)).delete(PRODUCT_ID);
        verify(emailService, times(1)).sendProductDeletedEmail(any(Product.class), any());
    }

    @Test(expected = ProductNotFoundException.class)
    public void testDeleteProductNotFound() {
        when(productDao.findById(PRODUCT_ID)).thenReturn(Optional.empty());

        productService.delete(PRODUCT_ID);
    }

    @Test
    public void testFindById() {
        when(productDao.findById(PRODUCT_ID)).thenReturn(Optional.of(mockProduct));

        Optional<Product> result = productService.findById(PRODUCT_ID);

        assertTrue(result.isPresent());
        assertEquals(mockProduct, result.get());
    }

    @Test
    public void testFilter() {
        QueryArguments conditions = new QueryArguments();
        Paginator<Product> mockPaginator = new Paginator<>(new ArrayList<>(), 0, 10, 0);
        when(productDao.filter(conditions, 0, "name", false)).thenReturn(mockPaginator);

        Paginator<Product> result = productService.filter(conditions, 0, "name", false);

        assertNotNull(result);
        verify(productDao, times(1)).filter(conditions, 0, "name", false);
    }

    @Test
    public void testFilterWithNegativePage() {
        QueryArguments conditions = new QueryArguments();
        Paginator<Product> mockPaginator = new Paginator<>(new ArrayList<>(), 0, 10, 0);
        when(productDao.filter(conditions, 0, "name", false)).thenReturn(mockPaginator);

        productService.filter(conditions, -1, "name", false);

        verify(productDao, times(1)).filter(conditions, 0, "name", false);
    }

    @Test
    public void testCanDeleteWithCancelledPools() {
        Set<Pool> pools = new HashSet<>();
        Pool mockPool = mock(Pool.class);
        when(mockPool.getStatus()).thenReturn(Pool.Status.CANCELLED);
        pools.add(mockPool);

        when(productDao.findById(PRODUCT_ID)).thenReturn(Optional.of(mockProduct));
        when(mockProduct.getPools()).thenReturn(pools);

        boolean result = productService.canDelete(PRODUCT_ID);

        assertTrue(result);
    }

    @Test
    public void testCanDeleteWithFinishedPools() {
        Set<Pool> pools = new HashSet<>();
        Pool mockPool = mock(Pool.class);
        when(mockPool.getStatus()).thenReturn(Pool.Status.FINISHED);
        pools.add(mockPool);

        when(productDao.findById(PRODUCT_ID)).thenReturn(Optional.of(mockProduct));
        when(mockProduct.getPools()).thenReturn(pools);

        boolean result = productService.canDelete(PRODUCT_ID);

        assertTrue(result);
    }

    @Test
    public void testCanDeleteWithAvailablePools() {
        Set<Pool> pools = new HashSet<>();
        Pool mockPool = mock(Pool.class);
        when(mockPool.getStatus()).thenReturn(Pool.Status.AVAILABLE);
        pools.add(mockPool);

        when(productDao.findById(PRODUCT_ID)).thenReturn(Optional.of(mockProduct));
        when(mockProduct.getPools()).thenReturn(pools);

        boolean result = productService.canDelete(PRODUCT_ID);

        assertFalse(result);
    }

    @Test
    public void testCanDeleteProductNotFound() {
        when(productDao.findById(PRODUCT_ID)).thenReturn(Optional.empty());

        boolean result = productService.canDelete(PRODUCT_ID);

        assertFalse(result);
    }

}

