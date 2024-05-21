package ar.edu.itba.paw.interfaces.service;

import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.User;

import java.util.List;
import java.util.Optional;

public interface CompanyService {

    Company create(final String name, final String address, final String email, final String phone, final int imageId, final User owner);

    Optional<Company> findById(final int id);

    List<Company> getAll();

}
