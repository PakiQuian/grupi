package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.ProductDao;
import ar.edu.itba.paw.interfaces.service.ProductService;
import ar.edu.itba.paw.models.Paginator;
import ar.edu.itba.paw.models.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Optional;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductDao productDao;

    @Autowired
    public ProductServiceImpl(final ProductDao productDao) {
        this.productDao = productDao;
    }

    @Override
    public Product create(final String name, final String description, final double price, final int companyId, final int imageId, final int categoryId) {
        return productDao.create(name, description, price, companyId, imageId, categoryId);
    }

    @Override
    public void edit(final int id, final String name, final String description, final double price, final int categoryId, final int imageId) {
        productDao.edit(id, name, description, price, categoryId, imageId);
    }

    @Override
    public Optional<Product> findById(final int id) {
        return productDao.findById(id);
    }

    @Override
    public Paginator<Product> getAll(final int page) {
        return productDao.getAll(page);
    }

    @Override
    public Paginator<Product> filter(final HashMap<String, Object> conditions, final int page) {
        return productDao.filter(conditions, page);
    }

}
