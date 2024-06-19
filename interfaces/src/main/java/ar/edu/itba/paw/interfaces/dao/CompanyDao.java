package ar.edu.itba.paw.interfaces.dao;

import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;

import java.util.List;
import java.util.Optional;

public interface CompanyDao {

    Company create(final String name, final String address, final String email, final String phone, final boolean validated, final String cbu, final int documentId, final User owner);

    void edit(final int id, final String address, final String email, final String phone, final boolean validated, final String cbu);

    Optional<Company> findById(final int id);

    List<Company> getAll();

    List<Company> getAllFromRequest(final Integer userId);

    Paginator<Company> filter(final QueryArguments conditions, final int page);

}
