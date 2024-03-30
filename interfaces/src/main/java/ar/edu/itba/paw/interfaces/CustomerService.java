package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Customer;
import java.util.Optional;

public interface CustomerService {

    public Customer create(final String email, final String address);

    public Optional<Customer> findById(final long id);
}
