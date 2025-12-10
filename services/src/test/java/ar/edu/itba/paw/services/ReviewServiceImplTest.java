package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.ReviewDao;
import ar.edu.itba.paw.interfaces.exception.ProductNotFoundException;
import ar.edu.itba.paw.interfaces.service.ProductService;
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
import java.util.Date;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class ReviewServiceImplTest {

    private static final int REVIEW_ID = 1;
    private static final int PRODUCT_ID = 1;
    private static final int USER_ID = 1;
    private static final String DESCRIPTION = "Great product!";
    private static final double RATING = 5.0;

    @InjectMocks
    private ReviewServiceImpl reviewService;

    @Mock
    private ReviewDao reviewDao;

    @Mock
    private ProductService productService;

    private Review mockReview;
    private User mockUser;
    private Product mockProduct;

    @Before
    public void setUp() {
        Location location = new Location(1, "Test Location");
        mockUser = new User(USER_ID, "user@test.com", "password", "User", "Test", location, false, true, null, null, false, 0, null);
        User owner = new User(2, "owner@test.com", "password", "Owner", "Test", location, false, true, null, null, false, 0, null);
        Company mockCompany = new Company(1, "Company", "Address", "company@test.com", "123456", true, "cbu", 1, owner);
        Category mockCategory = new Category(1, "Category", "icon");
        mockProduct = new Product(PRODUCT_ID, "Product", "Description", 100.0, 1, mockCompany, mockCategory);
        mockReview = new Review(mockUser, mockProduct, DESCRIPTION, RATING, new Date());
    }

    @Test
    public void testCreate() {
        when(productService.findById(PRODUCT_ID)).thenReturn(Optional.of(mockProduct));
        when(reviewDao.create(any(User.class), any(Product.class), anyString(), anyDouble()))
                .thenReturn(mockReview);

        Review result = reviewService.create(mockUser, PRODUCT_ID, DESCRIPTION, RATING);

        assertNotNull(result);
        verify(reviewDao, times(1)).create(eq(mockUser), eq(mockProduct), eq(DESCRIPTION), eq(RATING));
    }

    @Test(expected = ProductNotFoundException.class)
    public void testCreateProductNotFound() {
        when(productService.findById(PRODUCT_ID)).thenReturn(Optional.empty());

        reviewService.create(mockUser, PRODUCT_ID, DESCRIPTION, RATING);
    }

    @Test
    public void testEdit() {
        reviewService.edit(REVIEW_ID, "Updated description", 4.5);

        verify(reviewDao, times(1)).edit(REVIEW_ID, "Updated description", 4.5);
    }

    @Test
    public void testDelete() {
        reviewService.delete(REVIEW_ID);

        verify(reviewDao, times(1)).delete(REVIEW_ID);
    }

    @Test
    public void testFindById() {
        when(reviewDao.findById(REVIEW_ID)).thenReturn(Optional.of(mockReview));

        Optional<Review> result = reviewService.findById(REVIEW_ID);

        assertTrue(result.isPresent());
        assertEquals(mockReview, result.get());
    }

    @Test
    public void testFindByUserAndProduct() {
        when(reviewDao.findByUserAndProduct(USER_ID, PRODUCT_ID)).thenReturn(Optional.of(mockReview));

        Optional<Review> result = reviewService.findByUserAndProduct(USER_ID, PRODUCT_ID);

        assertTrue(result.isPresent());
        assertEquals(mockReview, result.get());
    }

    @Test
    public void testFilter() {
        QueryArguments conditions = new QueryArguments();
        Paginator<Review> mockPaginator = new Paginator<>(new ArrayList<>(), 0, 10, 0);
        when(reviewDao.filter(conditions, 0)).thenReturn(mockPaginator);

        Paginator<Review> result = reviewService.filter(conditions, 0);

        assertNotNull(result);
        verify(reviewDao, times(1)).filter(conditions, 0);
    }

}

