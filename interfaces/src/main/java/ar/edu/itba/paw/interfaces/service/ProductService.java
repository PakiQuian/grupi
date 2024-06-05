package ar.edu.itba.paw.interfaces.service;

import ar.edu.itba.paw.models.db.Category;
import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.db.Product;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;

import java.util.List;
import java.util.Optional;

public interface ProductService {

    Product create(final String name, final String description, final double price, final int imageId, final Company company, final Category category);

    void edit(final int id, final String name, final String description, final double price, final int imageId, final Category category);

    void delete(final int id);

    Optional<Product> findById(final int id);

    Paginator<Product> getAll(final int page);

    List<Product> getAllFromRequest(final Integer userId);

    Paginator<Product> filter(final QueryArguments conditions, final int page, String orderBy, Boolean desc);

}
