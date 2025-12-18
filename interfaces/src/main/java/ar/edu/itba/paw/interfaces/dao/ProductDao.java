package ar.edu.itba.paw.interfaces.dao;

import ar.edu.itba.paw.models.db.Category;
import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.Product;
import ar.edu.itba.paw.models.paginator.Paginator;

import java.util.List;
import java.util.Optional;

public interface ProductDao {

    Product create(final String name, final String description, final double price, final int documentId, final Company company, final Category category);

    void edit(final int id, final String name, final String description, final double price, final int documentId, final Category category);

    void delete(final int id);

    Optional<Product> findById(final int id);

    List<Product> getAllFromCompany(final int companyId);

    List<Product> getAllFromRequest(final Integer userId);

    Paginator<Product> filter(final String search, final Integer categoryId, final Integer companyId, final Double priceMin, final Double priceMax, final int page, String orderBy, boolean desc);

}
