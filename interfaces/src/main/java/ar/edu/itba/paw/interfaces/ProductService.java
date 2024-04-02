package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Product;

import java.util.List;
import java.util.Optional;

public interface ProductService {

    Product create(final String name, final String description, final double price, final long companyId);
    public List<Product> getProducts();

    Optional<Product> findById(final long id);
}