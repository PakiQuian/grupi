package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.ReviewDao;
import ar.edu.itba.paw.interfaces.exception.ProductNotFoundException;
import ar.edu.itba.paw.interfaces.service.ProductService;
import ar.edu.itba.paw.interfaces.service.ReviewService;
import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.Product;
import ar.edu.itba.paw.models.db.Review;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.paginator.Paginator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class ReviewServiceImpl implements ReviewService {

    private final ReviewDao reviewDao;
    private final ProductService productService;
    private final UserService userService;

    @Autowired
    public ReviewServiceImpl(final ReviewDao reviewDao, final ProductService productService, final UserService userService) {
        this.reviewDao = reviewDao;
        this.productService = productService;
        this.userService = userService;
    }

    @Transactional
    @Override
    public Review create(final User reviewer, final int productId, final String description, final double rating) {
        final Product product = productService.findById(productId).orElseThrow(ProductNotFoundException::new);
        return reviewDao.create(reviewer, product, description, rating);
    }

    @Transactional
    @Override
    public void edit(final int id, String description, double rating) {
        reviewDao.edit(id, description, rating);
    }

    @Transactional
    @Override
    public void delete(final int id) {
        reviewDao.delete(id);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Review> findById(final int id) {
        return reviewDao.findById(id);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Review> findByUserAndProduct(final int userId, final int productId) {
        return reviewDao.findByUserAndProduct(userId, productId);
    }

    @Transactional(readOnly = true)
    @Override
    public Paginator<Review> filter(final int productId, final Integer userId, int page) {
        return reviewDao.filter(productId, userId, page);
    }

    @Transactional(readOnly = true)
    @Override
    public boolean isReviewOwner(final int reviewId, final int userId, final Integer companyId) {
        final Optional<Review> review = reviewDao.findById(reviewId);
        if (review.isEmpty())
            return false;

        final Review r = review.get();
        final User reviewer = r.getReviewer();
        final Product product = r.getProduct();
        final Company company = product.getCompany();

        return reviewer.getId() == userId || (companyId != null && companyId == company.getId());
    }

}
