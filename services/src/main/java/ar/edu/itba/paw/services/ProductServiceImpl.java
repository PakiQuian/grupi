package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.ProductDao;
import ar.edu.itba.paw.interfaces.ProductService;
import ar.edu.itba.paw.models.Product;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductDao productDao;

    @Override
    public Product create(final String name, final String description, final double price, final long companyId, final long imageId,final String category) {
        return productDao.create(name, description, price, companyId, imageId,category);
    }

    @Override
    public List<Product> findProducts(final String name) {
        return name != null ? productDao.findProducts(name) : productDao.findProducts();
    }

    @Override
    public List<Product> findProductsCat(final String category) {
        return category != null ? productDao.findProductsCat(category) : productDao.findProducts();
    }

    @Override
    public Optional<Product> findById(final long id) {
        return productDao.findById(id);
    }
}
