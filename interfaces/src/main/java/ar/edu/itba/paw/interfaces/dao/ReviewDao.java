package ar.edu.itba.paw.interfaces.dao;

import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.Product;
import ar.edu.itba.paw.models.db.Review;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;

import java.util.Optional;

public interface ReviewDao {

    Review create(final User reviewer, Company reviewedCompany , Product reviewedProduct, final String description, final double rating);

    void edit(final int id, String description, double rating);

    void delete(final int id);

    Optional<Review> findById(final int id);

    Paginator<Review> filter(final QueryArguments conditions, final int page);
}
