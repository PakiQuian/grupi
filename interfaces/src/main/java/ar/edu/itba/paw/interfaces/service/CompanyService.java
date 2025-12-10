package ar.edu.itba.paw.interfaces.service;

import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.Document;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;

import java.util.List;
import java.util.Optional;

public interface CompanyService {

    Company create(final String name, final String address, final String email, final String phone, final String cbu, final Document document, final User owner);

    void edit(final int id, final String address, final String email, final String phone, final String cbu, final Document document);

    void validate(final int id);

    Optional<Company> findById(final int id);

    List<Company> getAll();

    Paginator<Company> filter(final QueryArguments conditions, final int page);

}
