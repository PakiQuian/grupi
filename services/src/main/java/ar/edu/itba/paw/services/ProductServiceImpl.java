package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.ProductDao;
import ar.edu.itba.paw.interfaces.service.ProductService;
import ar.edu.itba.paw.models.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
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
    public List<Product> findProducts(final String name) {
        return name != null ? productDao.findProducts(name) : productDao.findProducts();
    }

    @Override
    public List<Product> findProducts(final HashMap<String, Object> conditions) {
        return productDao.findProducts(conditions);
    }

    @Override
    public List<Product> findProductsCat(final int categoryId) {
        return productDao.findProductsByCat(categoryId);
    }

    @Override
    public Optional<Product> findById(final int id) {
        return productDao.findById(id);
    }

    @Override
    public List<Product> getProductsByCompany(final int companyId) {
        return productDao.getProductsByCompany(companyId);
    }

}
