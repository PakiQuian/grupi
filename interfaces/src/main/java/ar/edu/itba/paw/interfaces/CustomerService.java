package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Customer;
import java.util.Optional;

public interface CustomerService {

    Customer create(final String email, final String password, final String address);

    Optional<Customer> findById(final long id);

    Optional<Customer> findByEmail(final String email);

    void updatePassword(final String email, final String password);

}
