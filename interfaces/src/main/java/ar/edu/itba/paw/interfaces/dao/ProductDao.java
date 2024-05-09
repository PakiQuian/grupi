package ar.edu.itba.paw.interfaces.dao;

import ar.edu.itba.paw.models.Product;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

public interface ProductDao {

    Product create(final String name, final String description, final double price, final int companyId, final int imageId, final int category);

    void edit(final int id, final String name, final String description, final double price, final int categoryId, final int imageId);

    List<Product> findProducts();

    List<Product> findProducts(final String name);

    List<Product> findProducts(final HashMap<String, Object> conditions);

    List<Product> findProductsByCat(final int categoryId);

    Optional<Product> findById(final int id);

    List<Product> getProductsByCompany(final int companyId);

}
