package ar.edu.itba.paw.interfaces.service;

import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.Document;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.paginator.Paginator;

import java.util.Optional;

public interface CompanyService {

    Company create(final String name, final String address, final String email, final String phone, final String cbu, final String imageUri, final User owner);

    void edit(final int id, final String address, final String email, final String phone, final String cbu, final Document image);

    void patchCompany(final int id, final String address, final String email, final String phone, final String cbu, final String imageUri, final Boolean validated);

    void validate(final int id);

    Optional<Company> findById(final int id);

    Paginator<Company> filter(final String search, final Integer ownerId, final Boolean validated, final int page);

}
