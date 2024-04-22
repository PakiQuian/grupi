package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Product;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

public interface ProductDao {

    Product create(final String name, final String description, final double price, final long companyId, final long imageId, final long category);
    Product edit(final HashMap<String, Object> arguments, final long id);


    List<Product> findProducts();

    List<Product> findProducts(final String name);

    List<Product> findProductsCat(final long categoryId);

    Optional<Product> findById(final long id);
}
