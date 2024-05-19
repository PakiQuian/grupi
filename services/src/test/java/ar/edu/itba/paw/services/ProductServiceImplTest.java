package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.ProductDao;
import ar.edu.itba.paw.models.utils.Paginator;
import ar.edu.itba.paw.models.db.Product;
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
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

// TODO: reimplementar estos tests
//@RunWith(MockitoJUnitRunner.class)
//public class ProductServiceImplTest {
//
//    private static final int ID = 1;
//    private static final String NAME = "name";
//    private static final String DESCRIPTION = "description";
//    private static final double PRICE = 1.0;
//    private static final int COMPANY_ID = 1;
//    private static final int IMAGE_ID = 1;
//    private static final int CATEGORY_ID = 1;
//    private static final int PAGE = -1;
//
//    @InjectMocks
//    private ProductServiceImpl productService;
//
//    @Mock
//    private ProductDao mockDao;
//
//    @Test
//    public void testCreateProduct() {
//        Mockito.when(
//                mockDao.create(
//                        Mockito.eq(NAME),
//                        Mockito.eq(DESCRIPTION),
//                        Mockito.eq(PRICE),
//                        Mockito.eq(COMPANY_ID),
//                        Mockito.eq(IMAGE_ID),
//                        Mockito.eq(CATEGORY_ID)
//                )
//        ).thenReturn(new Product(ID, NAME, DESCRIPTION, PRICE, COMPANY_ID, IMAGE_ID, CATEGORY_ID));
//
//        Product maybeProduct = productService.create(NAME, DESCRIPTION, PRICE, COMPANY_ID, IMAGE_ID, CATEGORY_ID);
//
//        Assert.assertNotNull(maybeProduct);
//        Assert.assertEquals(ID, maybeProduct.getId());
//        Assert.assertEquals(NAME, maybeProduct.getName());
//        Assert.assertEquals(DESCRIPTION, maybeProduct.getDescription());
//        Assert.assertEquals(PRICE, maybeProduct.getPrice(), 0.0);
//        Assert.assertEquals(COMPANY_ID, maybeProduct.getCompanyId());
//        Assert.assertEquals(IMAGE_ID, maybeProduct.getImageId());
//    }
//
//    @Test
//    public void testFindById() {
//        Mockito.when(mockDao.findById(Mockito.eq(ID))).thenReturn(Optional.of(new Product(ID, NAME, DESCRIPTION, PRICE, COMPANY_ID, IMAGE_ID, CATEGORY_ID)));
//
//        Optional<Product> maybeProduct = productService.findById(ID);
//
//        Assert.assertNotNull(maybeProduct);
//        Assert.assertTrue(maybeProduct.isPresent());
//        Assert.assertEquals(ID, maybeProduct.get().getId());
//        Assert.assertEquals(NAME, maybeProduct.get().getName());
//        Assert.assertEquals(DESCRIPTION, maybeProduct.get().getDescription());
//        Assert.assertEquals(PRICE, maybeProduct.get().getPrice(), 0.0);
//        Assert.assertEquals(COMPANY_ID, maybeProduct.get().getCompanyId());
//        Assert.assertEquals(IMAGE_ID, maybeProduct.get().getImageId());
//    }
//
//    @Test
//    public void testFindByIdNotFound() {
//        Mockito.when(mockDao.findById(Mockito.eq(ID))).thenReturn(Optional.empty());
//
//        Optional<Product> maybeProduct = productService.findById(ID);
//
//        Assert.assertNotNull(maybeProduct);
//        Assert.assertFalse(maybeProduct.isPresent());
//    }
//
//    @Test
//    public void testFilterByName() {
//        List<Product> products = new ArrayList<>();
//        products.add(new Product(ID, NAME, DESCRIPTION, PRICE, COMPANY_ID, IMAGE_ID, CATEGORY_ID));
//
//        Paginator<Product> paginator = new Paginator<>(products, 0, 1, 1);
//
//        QueryArguments conditions = new QueryArguments();
//        conditions.put("p.name", NAME, QueryCondition.ILIKE, false);
//
//        Mockito.when(mockDao.filter(Mockito.eq(conditions), Mockito.eq(PAGE))).thenReturn(paginator);
//
//        Paginator<Product> maybeProducts = productService.filter(conditions, PAGE);
//
//        Assert.assertNotNull(maybeProducts);
//        Assert.assertEquals(1, maybeProducts.getList().size());
//        Assert.assertEquals(ID, maybeProducts.getList().getFirst().getId());
//        Assert.assertEquals(NAME, maybeProducts.getList().getFirst().getName());
//        Assert.assertEquals(DESCRIPTION, maybeProducts.getList().getFirst().getDescription());
//        Assert.assertEquals(PRICE, maybeProducts.getList().getFirst().getPrice(), 0.0);
//        Assert.assertEquals(COMPANY_ID, maybeProducts.getList().getFirst().getCompanyId());
//    }
//
//    @Test
//    public void testFilterEmpty() {
//        List<Product> products = new ArrayList<>();
//
//        QueryArguments conditions = new QueryArguments();
//        conditions.put("p.name", NAME, QueryCondition.ILIKE, false);
//
//        Paginator<Product> paginator = new Paginator<>(products, 0, 1, 0);
//
//        Mockito.when(mockDao.filter(Mockito.eq(conditions), Mockito.eq(PAGE))).thenReturn(paginator);
//
//        Paginator<Product> maybeProducts = productService.filter(conditions, PAGE);
//
//        Assert.assertNotNull(maybeProducts);
//        Assert.assertTrue(maybeProducts.getList().isEmpty());
//    }
//
//    @Test
//    public void testGetAll() {
//        List<Product> products = new ArrayList<>();
//        products.add(new Product(ID, NAME, DESCRIPTION, PRICE, COMPANY_ID, IMAGE_ID, CATEGORY_ID));
//
//        Paginator<Product> paginator = new Paginator<>(products, 0, 1, 1);
//
//        Mockito.when(mockDao.getAll(Mockito.eq(PAGE))).thenReturn(paginator);
//
//        Paginator<Product> maybeProducts = productService.getAll(PAGE);
//
//        Assert.assertNotNull(maybeProducts);
//        Assert.assertEquals(1, maybeProducts.getList().size());
//        Assert.assertEquals(ID, maybeProducts.getList().getFirst().getId());
//        Assert.assertEquals(NAME, maybeProducts.getList().getFirst().getName());
//        Assert.assertEquals(DESCRIPTION, maybeProducts.getList().getFirst().getDescription());
//        Assert.assertEquals(PRICE, maybeProducts.getList().getFirst().getPrice(), 0.0);
//        Assert.assertEquals(COMPANY_ID, maybeProducts.getList().getFirst().getCompanyId());
//    }
//
//    @Test
//    public void testGetAllEmpty() {
//        List<Product> products = new ArrayList<>();
//
//        Paginator<Product> paginator = new Paginator<>(products, 0, 1, 0);
//
//        Mockito.when(mockDao.getAll(Mockito.eq(PAGE))).thenReturn(paginator);
//
//        Paginator<Product> maybeProducts = productService.getAll(PAGE);
//
//        Assert.assertNotNull(maybeProducts);
//        Assert.assertTrue(maybeProducts.getList().isEmpty());
//    }
//
//}
