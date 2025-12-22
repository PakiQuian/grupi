package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.ProductDao;
import ar.edu.itba.paw.interfaces.exception.CategoryNotFoundException;
import ar.edu.itba.paw.interfaces.exception.DocumentNotFoundException;
import ar.edu.itba.paw.interfaces.exception.InvalidDocumentVisibilityException;
import ar.edu.itba.paw.interfaces.exception.ProductNotFoundException;
import ar.edu.itba.paw.interfaces.service.CategoryService;
import ar.edu.itba.paw.interfaces.service.DocumentService;
import ar.edu.itba.paw.interfaces.service.EmailService;
import ar.edu.itba.paw.interfaces.service.PoolService;
import ar.edu.itba.paw.interfaces.service.ProductService;
import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.db.*;
import ar.edu.itba.paw.models.paginator.Paginator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductDao productDao;
    private final DocumentService documentService;
    private final CategoryService categoryService;
    private final PoolService poolService;
    private final EmailService emailService;
    private final UserService userService;

    @Autowired
    public ProductServiceImpl(final ProductDao productDao, final DocumentService documentService, final CategoryService categoryService, @Lazy final PoolService poolService, final EmailService emailService, final UserService userService) {
        this.productDao = productDao;
        this.documentService = documentService;
        this.categoryService = categoryService;
        this.poolService = poolService;
        this.emailService = emailService;
        this.userService = userService;
    }

    @Transactional
    @Override
    public Product create(final String name, final String description, final double price, final String imageUri, final Company company, final String categoryUri) {
        final int imageId = extractIdFromUri(imageUri);
        final Document image = documentService.findById(imageId).orElseThrow(DocumentNotFoundException::new);
        if (!image.isPublic()) {
            throw new InvalidDocumentVisibilityException();
        }
        final int categoryId = extractIdFromUri(categoryUri);
        final Category category = categoryService.findById(categoryId).orElseThrow(CategoryNotFoundException::new);
        return productDao.create(name, description, price, image, company, category);
    }

    @Transactional
    @Override
    public void edit(final int id, final String name, final String description, final double price, final Document image, final Category category) {
        final Product product = productDao.findById(id).orElseThrow(ProductNotFoundException::new);
        final Document finalImage = image != null ? image : product.getImage();
        if (finalImage != null && !finalImage.isPublic()) {
            throw new InvalidDocumentVisibilityException();
        }
        productDao.edit(id, name, description, price, finalImage, category);
    }

    @Transactional
    @Override
    public void patchProduct(final int id, final String name, final String description, final Double price, final String imageUri, final String categoryUri) {
        final Product product = productDao.findById(id).orElseThrow(ProductNotFoundException::new);
        final String finalName = name != null ? name : product.getName();
        final String finalDescription = description != null ? description : product.getDescription();
        final double finalPrice = price != null ? price : product.getPrice();

        Document finalImage = product.getImage();
        if (imageUri != null) {
            final int documentId = extractIdFromUri(imageUri);
            finalImage = documentService.findById(documentId).orElseThrow(DocumentNotFoundException::new);
            if (!finalImage.isPublic()) {
                throw new InvalidDocumentVisibilityException();
            }
        }

        Category finalCategory = product.getCategory();
        if (categoryUri != null) {
            final int categoryId = extractIdFromUri(categoryUri);
            finalCategory = categoryService.findById(categoryId).orElseThrow(CategoryNotFoundException::new);
        }

        productDao.edit(id, finalName, finalDescription, finalPrice, finalImage, finalCategory);
    }

    @Transactional
    @Override
    public void delete(final int id) {
        final Product product = productDao.findById(id).orElseThrow(ProductNotFoundException::new);
        product.getPools().forEach(pool -> poolService.delete(pool.getId()));
        productDao.delete(id);
        emailService.sendProductDeletedEmail(product, LocaleContextHolder.getLocale());
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Product> findById(final int id) {
        return productDao.findById(id);
    }

    @Transactional(readOnly = true)
    @Override
    public Paginator<Product> filter(final String search, final Integer categoryId, final Integer companyId, final Double priceMin, final Double priceMax, final int page, final String orderBy, final boolean desc) {
        return productDao.filter(search, categoryId, companyId, priceMin, priceMax, Math.max(page, 0), orderBy, desc);
    }

    @Transactional(readOnly = true)
    @Override
    public boolean canDelete(final int id) {
        final Optional<Product> product = productDao.findById(id);
        if (product.isEmpty())
            return false;
        final Set<Pool> pools = product.get().getPools();
        return pools.stream().allMatch(pool -> List.of(Pool.Status.CANCELLED, Pool.Status.FINISHED).contains(pool.getStatus()));
    }

    @Transactional(readOnly = true)
    @Override
    public boolean isProductOwner(final int productId, final int userId) {
        final Optional<Product> product = productDao.findById(productId);
        if (product.isEmpty())
            return false;

        final Product p = product.get();
        final Company company = p.getCompany();
        final Optional<User> user = userService.findById(userId);

        return user.isPresent() && user.get().getCompany() != null
                && user.get().getCompany().getId() == company.getId();
    }

    @Transactional(readOnly = true)
    @Override
    public boolean isProductCompanyOwner(final int productId, final int companyId) {
        final Optional<Product> product = productDao.findById(productId);
        if (product.isEmpty())
            return false;

        final Product p = product.get();
        final Company company = p.getCompany();
        return company.getId() == companyId;
    }

    private int extractIdFromUri(final String uri) {
        if (uri == null || uri.isEmpty()) {
            throw new IllegalArgumentException("URI cannot be null or empty");
        }
        String[] parts = uri.split("/");
        String lastPart = parts[parts.length - 1];
        try {
            return Integer.parseInt(lastPart);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid URI format: last segment must be a number");
        }
    }

}
