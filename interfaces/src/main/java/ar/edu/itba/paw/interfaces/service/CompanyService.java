package ar.edu.itba.paw.interfaces.service;

import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.User;

import java.util.List;
import java.util.Optional;

public interface CompanyService {

    Company create(final String name, final String address, final String email, final String phone, final String cbu, final int imageId, final User owner);

    void edit(final int id, final String address, final String email, final String phone, final String cbu);

    Optional<Company> findById(final int id);

    List<Company> getAll();

    List<Company> getAllFromRequest(final Integer userId);

}
