package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.ProductDao;
import ar.edu.itba.paw.interfaces.service.CategoryService;
import ar.edu.itba.paw.interfaces.service.DocumentService;
import ar.edu.itba.paw.interfaces.service.PoolService;
import ar.edu.itba.paw.interfaces.service.ProductService;
import ar.edu.itba.paw.models.db.*;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductDao productDao;

    private final PoolService poolService;
    private final DocumentService documentService;
    private final CategoryService categoryService;

    @Autowired
    public ProductServiceImpl(final ProductDao productDao, final PoolService poolService, final DocumentService documentService, final CategoryService categoryService) {
        this.productDao = productDao;
        this.poolService = poolService;
        this.documentService = documentService;
        this.categoryService = categoryService;
    }

    @Transactional
    @Override
    public Product create(
            final String name,
            final String description,
            final double price,
            final String documentName,
            final String fileType,
            final byte[] file,
            final Company company,
            final int categoryId
    ) {
        final Category category = categoryService.findById(categoryId).orElseThrow();
        final Document document = documentService.create(documentName, fileType, file);
        return productDao.create(name, description, price, document.getId(), company, category);
    }

    @Transactional
    @Override
    public void edit(final int id, final String name, final String description, final double price, final int categoryId) {
        final Product product = productDao.findById(id).orElseThrow();
        final Category category = categoryService.findById(categoryId).orElseThrow();
        productDao.edit(id, name, description, price, product.getDocumentId(), category);
    }

    @Transactional
    @Override
    public void uploadImage(final int id, final String documentName, final String fileType, final byte[] bytes) {
        final Product product = productDao.findById(id).orElseThrow();
        documentService.delete(product.getDocumentId());
        final Document document = documentService.create(documentName, fileType, bytes);
        productDao.edit(id, product.getName(), product.getDescription(), product.getPrice(), document.getId(), product.getCategory());
    }

    @Transactional
    @Override
    public void delete(final int id) {
        Product product = productDao.findById(id).orElseThrow();
        product.getPools().forEach(pool -> poolService.delete(pool.getId()));
        productDao.delete(id);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Product> findById(final int id) {
        return productDao.findById(id);
    }

    @Transactional(readOnly = true)
    @Override
    public Paginator<Product> getAll(final int page) {
        return productDao.getAll(page);
    }

    @Transactional(readOnly = true)
    @Override
    public List<Product> getAllFromRequest(final Integer userId) {
        return productDao.getAllFromRequest(userId);
    }

    @Transactional(readOnly = true)
    @Override
    public Paginator<Product> filter(final QueryArguments conditions, final int page, final String orderBy, final Boolean desc) {
        return productDao.filter(conditions, Math.max(page, 0), orderBy, desc);
    }

}
