package ar.edu.itba.paw.interfaces.dao;

import ar.edu.itba.paw.models.Paginator;
import ar.edu.itba.paw.models.Product;

import java.util.HashMap;
import java.util.Optional;

public interface ProductDao {

    Product create(final String name, final String description, final double price, final int companyId, final int imageId, final int category);

    void edit(final int id, final String name, final String description, final double price, final int categoryId, final int imageId);

    void delete(final int id);

    Optional<Product> findById(final int id);

    Paginator<Product> getAll(final int page);

    Paginator<Product> filter(final HashMap<String, Object> conditions, final int page);

}
