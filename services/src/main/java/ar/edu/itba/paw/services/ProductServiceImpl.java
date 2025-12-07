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
import java.util.Set;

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
            final Document image,
            final Company company,
            final Category category
    ) {
        return productDao.create(name, description, price, image.getId(), company, category);
    }

    @Transactional
    @Override
    public void edit(final int id, final String name, final String description, final double price, final Document image, final Category category) {
        final Product product = productDao.findById(id).orElseThrow(ProductNotFoundException::new);
        productDao.edit(id, name, description, price, image != null ? image.getId() : product.getDocumentId(), category);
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
    public Paginator<Product> filter(final QueryArguments conditions, final int page, final String orderBy, final Boolean desc) {
        return productDao.filter(conditions, Math.max(page, 0), orderBy, desc);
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

}
