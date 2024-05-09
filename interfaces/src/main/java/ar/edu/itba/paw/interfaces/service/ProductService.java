package ar.edu.itba.paw.interfaces.service;

import ar.edu.itba.paw.models.Product;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

public interface ProductService {

    Product create(final String name, final String description, final double price, final int companyId, final int imageId, final int categoryId);

    void edit(final int id, final String name, final String description, final double price, final int categoryId, final int imageId);

    Optional<Product> findById(final int id);

    List<Product> getAll();

    List<Product> filter(final HashMap<String, Object> conditions);

}
