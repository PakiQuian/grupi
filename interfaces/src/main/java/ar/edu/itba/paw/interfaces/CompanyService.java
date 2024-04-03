package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Company;
import java.util.Optional;

public interface CompanyService {

    Company create(final String name);

    Optional<Company> findById(final long id);

    Optional<Company> findByName(final String name);
}
