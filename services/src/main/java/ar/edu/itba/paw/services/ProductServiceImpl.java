package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.ProductDao;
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

    @Autowired
    public ProductServiceImpl(final ProductDao productDao) {
        this.productDao = productDao;
    }

    @Transactional
    @Override
    public Product create(final String name, final String description, final double price, final int imageId, final Company company, final Category category) {
        return productDao.create(name, description, price, imageId, company, category);
    }

    @Transactional
    @Override
    public void edit(final int id, final String name, final String description, final double price, final int imageId, final Category category) {
        productDao.edit(id, name, description, price, imageId, category);
    }

    @Transactional
    @Override
    public void delete(final int id) {
        Product product = productDao.findById(id).orElseThrow();
        product.getPools().forEach(pool -> pool.setStatus(Pool.Status.CANCELLED));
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
