package ar.edu.itba.paw.interfaces.service;

import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.User;

import java.util.List;
import java.util.Optional;

public interface CompanyService {

    Company create(final String email, final String password, final String firstName, final String lastName, final int locationId, final String name, final String address, final String contactEmail, final String phone, final String cbu, final String documentName, final String fileType, final byte[] bytes);

    void edit(final int id, final String address, final String email, final String phone, final String cbu);

    Optional<Company> findById(final int id);

    List<Company> getAll();

    List<Company> getAllFromRequest(final Integer userId);

}
