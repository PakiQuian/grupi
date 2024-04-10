package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Company;

import java.util.List;
import java.util.Optional;

public interface CompanyService {

    Company create(final String name, final String address, final String email, final String phone);

    Optional<Company> findById(final long id);

    Optional<Company> findByName(final String name);

    List<Company> getAll();

}
