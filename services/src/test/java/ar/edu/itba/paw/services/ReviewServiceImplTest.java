package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.ReviewDao;
import ar.edu.itba.paw.interfaces.exception.ProductNotFoundException;
import ar.edu.itba.paw.interfaces.service.ProductService;
import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.Product;
import ar.edu.itba.paw.models.db.Review;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.paginator.Paginator;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

@RunWith(MockitoJUnitRunner.class)
public class ReviewServiceImplTest {

    @Mock
    private ReviewDao reviewDao;

    @Mock
    private ProductService productService;

    @InjectMocks
    private ReviewServiceImpl reviewService;

    // Tests for create
    @Test
    public void testCreateReviewSuccessfully() {
        User reviewer = Mockito.mock(User.class);
        int productId = 1;
        String description = "Great product!";
        double rating = 4.5;
        Product product = Mockito.mock(Product.class);
        Review review = Mockito.mock(Review.class);

        Mockito.when(productService.findById(productId)).thenReturn(Optional.of(product));
        Mockito.when(reviewDao.create(reviewer, product, description, rating)).thenReturn(review);

        Review result = reviewService.create(reviewer, productId, description, rating);

        Assert.assertNotNull(result);
        Assert.assertEquals(review, result);
        Mockito.verify(productService, Mockito.times(1)).findById(productId);
        Mockito.verify(reviewDao, Mockito.times(1)).create(reviewer, product, description, rating);
    }

    @Test
    public void testCreateReviewWithNonExistentProduct() {
        User reviewer = Mockito.mock(User.class);
        int productId = 999;
        String description = "Great product!";
        double rating = 4.5;

        Mockito.when(productService.findById(productId)).thenReturn(Optional.empty());

        Assert.assertThrows(ProductNotFoundException.class, () ->
                reviewService.create(reviewer, productId, description, rating)
        );
        Mockito.verify(productService, Mockito.times(1)).findById(productId);
        Mockito.verify(reviewDao, Mockito.never()).create(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.anyDouble());
    }

    @Test
    public void testCreateReviewWithDifferentRating() {
        User reviewer = Mockito.mock(User.class);
        int productId = 1;
        String description = "Excellent!";
        double rating = 5.0;
        Product product = Mockito.mock(Product.class);
        Review review = Mockito.mock(Review.class);

        Mockito.when(productService.findById(productId)).thenReturn(Optional.of(product));
        Mockito.when(reviewDao.create(reviewer, product, description, rating)).thenReturn(review);

        Review result = reviewService.create(reviewer, productId, description, rating);

        Assert.assertNotNull(result);
        Assert.assertEquals(review, result);
    }

    // Tests for edit
    @Test
    public void testEditReviewSuccessfully() {
        int reviewId = 1;
        String newDescription = "Updated review";
        double newRating = 3.5;

        reviewService.edit(reviewId, newDescription, newRating);

        Mockito.verify(reviewDao, Mockito.times(1)).edit(reviewId, newDescription, newRating);
    }

    @Test
    public void testEditReviewWithDifferentValues() {
        int reviewId = 42;
        String newDescription = "Much better now!";
        double newRating = 4.8;

        reviewService.edit(reviewId, newDescription, newRating);

        Mockito.verify(reviewDao, Mockito.times(1)).edit(reviewId, newDescription, newRating);
    }

    // Tests for delete
    @Test
    public void testDeleteReviewSuccessfully() {
        int reviewId = 1;

        reviewService.delete(reviewId);

        Mockito.verify(reviewDao, Mockito.times(1)).delete(reviewId);
    }

    @Test
    public void testDeleteReviewWithDifferentId() {
        int reviewId = 99;

        reviewService.delete(reviewId);

        Mockito.verify(reviewDao, Mockito.times(1)).delete(reviewId);
    }

    // Tests for findById
    @Test
    public void testFindByIdExists() {
        int reviewId = 1;
        Review review = Mockito.mock(Review.class);

        Mockito.when(reviewDao.findById(reviewId)).thenReturn(Optional.of(review));

        Optional<Review> result = reviewService.findById(reviewId);

        Assert.assertTrue(result.isPresent());
        Assert.assertEquals(review, result.get());
        Mockito.verify(reviewDao, Mockito.times(1)).findById(reviewId);
    }

    @Test
    public void testFindByIdNotExists() {
        int reviewId = 999;

        Mockito.when(reviewDao.findById(reviewId)).thenReturn(Optional.empty());

        Optional<Review> result = reviewService.findById(reviewId);

        Assert.assertFalse(result.isPresent());
        Mockito.verify(reviewDao, Mockito.times(1)).findById(reviewId);
    }

    @Test
    public void testFindByIdWithDifferentId() {
        int reviewId = 42;
        Review review = Mockito.mock(Review.class);

        Mockito.when(reviewDao.findById(reviewId)).thenReturn(Optional.of(review));

        Optional<Review> result = reviewService.findById(reviewId);

        Assert.assertTrue(result.isPresent());
        Assert.assertEquals(review, result.get());
    }

    // Tests for findByUserAndProduct
    @Test
    public void testFindByUserAndProductExists() {
        int userId = 10;
        int productId = 1;
        Review review = Mockito.mock(Review.class);

        Mockito.when(reviewDao.findByUserAndProduct(userId, productId)).thenReturn(Optional.of(review));

        Optional<Review> result = reviewService.findByUserAndProduct(userId, productId);

        Assert.assertTrue(result.isPresent());
        Assert.assertEquals(review, result.get());
        Mockito.verify(reviewDao, Mockito.times(1)).findByUserAndProduct(userId, productId);
    }

    @Test
    public void testFindByUserAndProductNotExists() {
        int userId = 10;
        int productId = 1;

        Mockito.when(reviewDao.findByUserAndProduct(userId, productId)).thenReturn(Optional.empty());

        Optional<Review> result = reviewService.findByUserAndProduct(userId, productId);

        Assert.assertFalse(result.isPresent());
        Mockito.verify(reviewDao, Mockito.times(1)).findByUserAndProduct(userId, productId);
    }

    @Test
    public void testFindByUserAndProductWithDifferentIds() {
        int userId = 42;
        int productId = 99;
        Review review = Mockito.mock(Review.class);

        Mockito.when(reviewDao.findByUserAndProduct(userId, productId)).thenReturn(Optional.of(review));

        Optional<Review> result = reviewService.findByUserAndProduct(userId, productId);

        Assert.assertTrue(result.isPresent());
        Assert.assertEquals(review, result.get());
    }

    // Tests for filter
    @Test
    public void testFilterWithAllParameters() {
        int productId = 1;
        Integer userId = 10;
        int page = 0;
        Review review1 = Mockito.mock(Review.class);
        Review review2 = Mockito.mock(Review.class);
        Paginator<Review> paginator = new Paginator<>(Arrays.asList(review1, review2), page, 12, 2);

        Mockito.when(reviewDao.filter(productId, userId, page)).thenReturn(paginator);

        Paginator<Review> result = reviewService.filter(productId, userId, page);

        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.getList().size());
        Assert.assertEquals(review1, result.getList().get(0));
        Assert.assertEquals(review2, result.getList().get(1));
        Mockito.verify(reviewDao, Mockito.times(1)).filter(productId, userId, page);
    }

    @Test
    public void testFilterWithNullUserId() {
        int productId = 1;
        int page = 0;
        Review review = Mockito.mock(Review.class);
        Paginator<Review> paginator = new Paginator<>(Collections.singletonList(review), page, 12, 1);

        Mockito.when(reviewDao.filter(productId, null, page)).thenReturn(paginator);

        Paginator<Review> result = reviewService.filter(productId, null, page);

        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.getList().size());
        Mockito.verify(reviewDao, Mockito.times(1)).filter(productId, null, page);
    }

    @Test
    public void testFilterWithEmptyResult() {
        int productId = 1;
        Integer userId = 10;
        int page = 0;
        Paginator<Review> paginator = new Paginator<>();

        Mockito.when(reviewDao.filter(productId, userId, page)).thenReturn(paginator);

        Paginator<Review> result = reviewService.filter(productId, userId, page);

        Assert.assertNotNull(result);
        Assert.assertEquals(0, result.getList().size());
        Mockito.verify(reviewDao, Mockito.times(1)).filter(productId, userId, page);
    }

    @Test
    public void testFilterWithDifferentPage() {
        int productId = 1;
        Integer userId = 10;
        int page = 2;
        Review review = Mockito.mock(Review.class);
        Paginator<Review> paginator = new Paginator<>(Collections.singletonList(review), page, 12, 1);

        Mockito.when(reviewDao.filter(productId, userId, page)).thenReturn(paginator);

        Paginator<Review> result = reviewService.filter(productId, userId, page);

        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.getList().size());
    }

    // Tests for isReviewOwner
    @Test
    public void testIsReviewOwnerWhenUserIsReviewer() {
        int reviewId = 1;
        int userId = 10;
        Review review = Mockito.mock(Review.class);
        User reviewer = Mockito.mock(User.class);
        Product product = Mockito.mock(Product.class);
        Company company = Mockito.mock(Company.class);

        Mockito.when(reviewDao.findById(reviewId)).thenReturn(Optional.of(review));
        Mockito.when(review.getReviewer()).thenReturn(reviewer);
        Mockito.when(reviewer.getId()).thenReturn(userId);
        Mockito.when(review.getProduct()).thenReturn(product);
        Mockito.when(product.getCompany()).thenReturn(company);

        boolean result = reviewService.isReviewOwner(reviewId, userId, null);

        Assert.assertTrue(result);
        Mockito.verify(reviewDao, Mockito.times(1)).findById(reviewId);
    }

    @Test
    public void testIsReviewOwnerWhenUserIsNotReviewer() {
        int reviewId = 1;
        int userId = 10;
        Review review = Mockito.mock(Review.class);
        User reviewer = Mockito.mock(User.class);
        Product product = Mockito.mock(Product.class);
        Company company = Mockito.mock(Company.class);

        Mockito.when(reviewDao.findById(reviewId)).thenReturn(Optional.of(review));
        Mockito.when(review.getReviewer()).thenReturn(reviewer);
        Mockito.when(reviewer.getId()).thenReturn(99);
        Mockito.when(review.getProduct()).thenReturn(product);
        Mockito.when(product.getCompany()).thenReturn(company);

        boolean result = reviewService.isReviewOwner(reviewId, userId, null);

        Assert.assertFalse(result);
    }

    @Test
    public void testIsReviewOwnerWhenCompanyMatches() {
        int reviewId = 1;
        int userId = 99;
        Integer companyId = 5;
        Review review = Mockito.mock(Review.class);
        User reviewer = Mockito.mock(User.class);
        Product product = Mockito.mock(Product.class);
        Company company = Mockito.mock(Company.class);

        Mockito.when(reviewDao.findById(reviewId)).thenReturn(Optional.of(review));
        Mockito.when(review.getReviewer()).thenReturn(reviewer);
        Mockito.when(reviewer.getId()).thenReturn(10);
        Mockito.when(review.getProduct()).thenReturn(product);
        Mockito.when(product.getCompany()).thenReturn(company);
        Mockito.when(company.getId()).thenReturn(companyId);

        boolean result = reviewService.isReviewOwner(reviewId, userId, companyId);

        Assert.assertTrue(result);
    }

    @Test
    public void testIsReviewOwnerWhenCompanyDoesNotMatch() {
        int reviewId = 1;
        int userId = 99;
        Integer companyId = 5;
        Review review = Mockito.mock(Review.class);
        User reviewer = Mockito.mock(User.class);
        Product product = Mockito.mock(Product.class);
        Company company = Mockito.mock(Company.class);

        Mockito.when(reviewDao.findById(reviewId)).thenReturn(Optional.of(review));
        Mockito.when(review.getReviewer()).thenReturn(reviewer);
        Mockito.when(reviewer.getId()).thenReturn(10);
        Mockito.when(review.getProduct()).thenReturn(product);
        Mockito.when(product.getCompany()).thenReturn(company);
        Mockito.when(company.getId()).thenReturn(99);

        boolean result = reviewService.isReviewOwner(reviewId, userId, companyId);

        Assert.assertFalse(result);
    }

    @Test
    public void testIsReviewOwnerWhenReviewNotFound() {
        int reviewId = 999;
        int userId = 10;

        Mockito.when(reviewDao.findById(reviewId)).thenReturn(Optional.empty());

        boolean result = reviewService.isReviewOwner(reviewId, userId, null);

        Assert.assertFalse(result);
        Mockito.verify(reviewDao, Mockito.times(1)).findById(reviewId);
    }

    @Test
    public void testIsReviewOwnerWithNullCompanyId() {
        int reviewId = 1;
        int userId = 10;
        Review review = Mockito.mock(Review.class);
        User reviewer = Mockito.mock(User.class);
        Product product = Mockito.mock(Product.class);
        Company company = Mockito.mock(Company.class);

        Mockito.when(reviewDao.findById(reviewId)).thenReturn(Optional.of(review));
        Mockito.when(review.getReviewer()).thenReturn(reviewer);
        Mockito.when(reviewer.getId()).thenReturn(userId);
        Mockito.when(review.getProduct()).thenReturn(product);
        Mockito.when(product.getCompany()).thenReturn(company);

        boolean result = reviewService.isReviewOwner(reviewId, userId, null);

        Assert.assertTrue(result);
    }

    @Test
    public void testIsReviewOwnerWhenBothUserAndCompanyMatch() {
        int reviewId = 1;
        int userId = 10;
        Integer companyId = 5;
        Review review = Mockito.mock(Review.class);
        User reviewer = Mockito.mock(User.class);
        Product product = Mockito.mock(Product.class);
        Company company = Mockito.mock(Company.class);

        Mockito.when(reviewDao.findById(reviewId)).thenReturn(Optional.of(review));
        Mockito.when(review.getReviewer()).thenReturn(reviewer);
        Mockito.when(reviewer.getId()).thenReturn(userId);
        Mockito.when(review.getProduct()).thenReturn(product);
        Mockito.when(product.getCompany()).thenReturn(company);

        boolean result = reviewService.isReviewOwner(reviewId, userId, companyId);

        Assert.assertTrue(result);
    }
}
