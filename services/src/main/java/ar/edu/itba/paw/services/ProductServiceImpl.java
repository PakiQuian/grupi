package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.ProductDao;
import ar.edu.itba.paw.interfaces.ProductService;
import ar.edu.itba.paw.models.Product;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductDao productDao;

    @Override
    public Product create(final String name, final String description, final double price, final int companyId, final int imageId, final int categoryId){
        return productDao.create(name, description, price, companyId, imageId, categoryId);
    }

    @Override
    public Product edit(final HashMap<String, Object> arguments, final long id){
        return productDao.edit(arguments,id);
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

}
