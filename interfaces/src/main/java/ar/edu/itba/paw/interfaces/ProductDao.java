package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Product;
import java.util.Optional;

public interface ProductDao {

    Product create(final String name, final String description, final double price, final long companyId);

    Optional<Product> findById(final long id);
}