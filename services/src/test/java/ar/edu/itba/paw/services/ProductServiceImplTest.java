package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.ProductDao;
import ar.edu.itba.paw.models.Product;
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
public class ProductServiceImplTest {

    private static final long ID = 1;
    private static final String NAME = "name";
    private static final String DESCRIPTION = "description";
    private static final double PRICE = 1.0;
    private static final long COMPANY_ID = 1;
    private static final long IMAGE_ID = 1;
    private static final long CATEGORY_ID = 1;

    @InjectMocks
    private ProductServiceImpl productService = new ProductServiceImpl();

    @Mock
    private ProductDao mockDao;

    @Test
    public void testCreateProduct() {
        Mockito.when(
                mockDao.create(
                        Mockito.eq(NAME),
                        Mockito.eq(DESCRIPTION),
                        Mockito.eq(PRICE),
                        Mockito.eq(COMPANY_ID),
                        Mockito.eq(IMAGE_ID),
                        Mockito.eq(CATEGORY_ID)
                )
        ).thenReturn(new Product(ID, NAME, DESCRIPTION, PRICE, COMPANY_ID, IMAGE_ID, CATEGORY_ID));

        Product maybeProduct = productService.create(NAME, DESCRIPTION, PRICE, COMPANY_ID, IMAGE_ID, CATEGORY_ID);

        Assert.assertNotNull(maybeProduct);
        Assert.assertEquals(ID, maybeProduct.getId());
        Assert.assertEquals(NAME, maybeProduct.getName());
        Assert.assertEquals(DESCRIPTION, maybeProduct.getDescription());
        Assert.assertEquals(PRICE, maybeProduct.getPrice(), 0.0);
        Assert.assertEquals(COMPANY_ID, maybeProduct.getCompanyId());
        Assert.assertEquals(IMAGE_ID, maybeProduct.getImageId());
    }

    @Test
    public void testFindById() {
        Mockito.when(mockDao.findById(Mockito.eq(ID))).thenReturn(Optional.of(new Product(ID, NAME, DESCRIPTION, PRICE, COMPANY_ID, IMAGE_ID, CATEGORY_ID)));

        Optional<Product> maybeProduct = productService.findById(ID);

        Assert.assertNotNull(maybeProduct);
        Assert.assertTrue(maybeProduct.isPresent());
        Assert.assertEquals(ID, maybeProduct.get().getId());
        Assert.assertEquals(NAME, maybeProduct.get().getName());
        Assert.assertEquals(DESCRIPTION, maybeProduct.get().getDescription());
        Assert.assertEquals(PRICE, maybeProduct.get().getPrice(), 0.0);
        Assert.assertEquals(COMPANY_ID, maybeProduct.get().getCompanyId());
        Assert.assertEquals(IMAGE_ID, maybeProduct.get().getImageId());
    }

    @Test
    public void testFindByIdNotFound() {
        Mockito.when(mockDao.findById(Mockito.eq(ID))).thenReturn(Optional.empty());

        Optional<Product> maybeProduct = productService.findById(ID);

        Assert.assertNotNull(maybeProduct);
        Assert.assertFalse(maybeProduct.isPresent());
    }

    @Test
    public void testFindProducts() {
        List<Product> products = new ArrayList<>();
        products.add(new Product(ID, NAME, DESCRIPTION, PRICE, COMPANY_ID, IMAGE_ID, CATEGORY_ID));

        Mockito.when(mockDao.findProducts(Mockito.eq(NAME))).thenReturn(products);

        List<Product> maybeProducts = productService.findProducts(NAME);

        Assert.assertNotNull(maybeProducts);
        Assert.assertEquals(1, maybeProducts.size());
        Assert.assertEquals(ID, maybeProducts.get(0).getId());
        Assert.assertEquals(NAME, maybeProducts.get(0).getName());
        Assert.assertEquals(DESCRIPTION, maybeProducts.get(0).getDescription());
        Assert.assertEquals(PRICE, maybeProducts.get(0).getPrice(), 0.0);
        Assert.assertEquals(COMPANY_ID, maybeProducts.get(0).getCompanyId());
    }

    @Test
    public void testFindProductsEmpty() {
        List<Product> products = new ArrayList<>();

        Mockito.when(mockDao.findProducts(Mockito.eq(NAME))).thenReturn(products);

        List<Product> maybeProducts = productService.findProducts(NAME);

        Assert.assertNotNull(maybeProducts);
        Assert.assertTrue(maybeProducts.isEmpty());
    }

    @Test
    public void testFindProductsNull() {
        List<Product> products = new ArrayList<>();
        products.add(new Product(ID, NAME, DESCRIPTION, PRICE, COMPANY_ID, IMAGE_ID, CATEGORY_ID));

        Mockito.when(mockDao.findProducts()).thenReturn(products);

        List<Product> maybeProducts = productService.findProducts(null);

        Assert.assertNotNull(maybeProducts);
        Assert.assertEquals(1, maybeProducts.size());
        Assert.assertEquals(ID, maybeProducts.get(0).getId());
        Assert.assertEquals(NAME, maybeProducts.get(0).getName());
        Assert.assertEquals(DESCRIPTION, maybeProducts.get(0).getDescription());
        Assert.assertEquals(PRICE, maybeProducts.get(0).getPrice(), 0.0);
        Assert.assertEquals(COMPANY_ID, maybeProducts.get(0).getCompanyId());
    }

    @Test
    public void testFindProductsNullEmpty() {
        List<Product> products = new ArrayList<>();

        Mockito.when(mockDao.findProducts()).thenReturn(products);

        List<Product> maybeProducts = productService.findProducts(null);

        Assert.assertNotNull(maybeProducts);
        Assert.assertTrue(maybeProducts.isEmpty());
    }

    @Test
    public void testFindProductsByCat(){
        List<Product> products = new ArrayList<>();
        products.add(new Product(ID, NAME, DESCRIPTION, PRICE, COMPANY_ID, IMAGE_ID, CATEGORY_ID));

        Mockito.when(mockDao.findProductsCat(Mockito.eq(CATEGORY_ID))).thenReturn(products);

        List<Product> maybeProducts = productService.findProductsCat(CATEGORY_ID);

        Assert.assertNotNull(maybeProducts);
        Assert.assertEquals(1, maybeProducts.size());
        Assert.assertEquals(ID, maybeProducts.get(0).getId());
        Assert.assertEquals(NAME, maybeProducts.get(0).getName());
        Assert.assertEquals(DESCRIPTION, maybeProducts.get(0).getDescription());
        Assert.assertEquals(PRICE, maybeProducts.get(0).getPrice(), 0.0);
        Assert.assertEquals(COMPANY_ID, maybeProducts.get(0).getCompanyId());
    }

    @Test
    public void testFindProductsByCatEmpty(){
        List<Product> products = new ArrayList<>();

        Mockito.when(mockDao.findProductsCat(Mockito.eq(CATEGORY_ID))).thenReturn(products);

        List<Product> maybeProducts = productService.findProductsCat(CATEGORY_ID);

        Assert.assertNotNull(maybeProducts);
        Assert.assertTrue(maybeProducts.isEmpty());
    }

    @Test
    public void testFindProductsByCatDifferentId(){
        List<Product> products = new ArrayList<>();
        products.add(new Product(ID, NAME, DESCRIPTION, PRICE, COMPANY_ID, IMAGE_ID, CATEGORY_ID));

        Mockito.when(mockDao.findProducts()).thenReturn(products);

        List<Product> maybeProducts = productService.findProductsCat(CATEGORY_ID+1);

        Assert.assertNotNull(maybeProducts);
        Assert.assertTrue(maybeProducts.isEmpty());
    }

}
