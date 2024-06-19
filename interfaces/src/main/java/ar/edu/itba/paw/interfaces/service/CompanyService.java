package ar.edu.itba.paw.interfaces.service;

import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;

import java.util.List;
import java.util.Optional;

public interface CompanyService {

    Company create(final String email, final String password, final String firstName, final String lastName, final Location location, final String name, final String address, final String contactEmail, final String phone, final String cbu, final String imageName, final String imageFileType, final byte[] imageBytes);

    void edit(final int id, final String address, final String email, final String phone, final String cbu);

    void validate(final int id);

    Optional<Company> findById(final int id);

    List<Company> getAll();

    List<Company> getAllFromRequest(final Integer userId);

    Paginator<Company> filter(final QueryArguments conditions, final int page);

}
