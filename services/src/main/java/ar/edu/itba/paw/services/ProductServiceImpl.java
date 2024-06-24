package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.ProductDao;
import ar.edu.itba.paw.interfaces.exception.ProductNotFoundException;
import ar.edu.itba.paw.interfaces.service.DocumentService;
import ar.edu.itba.paw.interfaces.service.EmailService;
import ar.edu.itba.paw.interfaces.service.PoolService;
import ar.edu.itba.paw.interfaces.service.ProductService;
import ar.edu.itba.paw.models.db.*;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductDao productDao;

    private final PoolService poolService;
    private final DocumentService documentService;
    private final EmailService emailService;

    @Autowired
    public ProductServiceImpl(final ProductDao productDao, final PoolService poolService, final DocumentService documentService, final EmailService emailService) {
        this.productDao = productDao;
        this.poolService = poolService;
        this.documentService = documentService;
        this.emailService = emailService;
    }

    @Transactional
    @Override
    public Product create(
            final String name,
            final String description,
            final double price,
            final String imageName,
            final String imageFileType,
            final byte[] imageBytes,
            final Company company,
            final Category category
    ) {
        final Document document = documentService.create(imageName, imageFileType, imageBytes);
        return productDao.create(name, description, price, document.getId(), company, category);
    }

    @Transactional
    @Override
    public void edit(final int id, final String name, final String description, final double price, final Category category) {
        final Product product = productDao.findById(id).orElseThrow(ProductNotFoundException::new);
        productDao.edit(id, name, description, price, product.getDocumentId(), category);
    }

    @Transactional
    @Override
    public void uploadImage(final int id, final String imageName, final String imageFileType, final byte[] imageBytes) {
        final Product product = productDao.findById(id).orElseThrow(ProductNotFoundException::new);
        documentService.delete(product.getDocumentId());
        final Document document = documentService.create(imageName, imageFileType, imageBytes);
        productDao.edit(id, product.getName(), product.getDescription(), product.getPrice(), document.getId(), product.getCategory());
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
    public List<Product> getAllFromCompany(final int companyId) {
        return productDao.getAllFromCompany(companyId);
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
