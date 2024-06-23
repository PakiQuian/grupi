package ar.edu.itba.paw.interfaces.service;

import ar.edu.itba.paw.models.db.Category;
import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.Product;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;

import java.util.List;
import java.util.Optional;

public interface ProductService {

    Product create(final String name, final String description, final double price, final String imageName, final String imageFileType, final byte[] imageBytes, final Company company, final Category category);

    void edit(final int id, final String name, final String description, final double price, final Category category);

    void uploadImage(final int id, final String imageName, final String imageFileType, final byte[] imageBytes);

    void delete(final int id);

    Optional<Product> findById(final int id);

    List<Product> getAllFromCompany(final int companyId);

    List<Product> getAllFromRequest(final Integer userId);

    Paginator<Product> filter(final QueryArguments conditions, final int page, String orderBy, Boolean desc);

}
