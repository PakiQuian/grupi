package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.CustomerDao;
import ar.edu.itba.paw.interfaces.CustomerService;
import ar.edu.itba.paw.models.Customer;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CustomerServiceImpl implements CustomerService {

    @Autowired
    private CustomerDao customerDao;

    @Override
    public Customer create(final String email, final String password, final String address) {
        return customerDao.create(email, password, address);
    }

    @Override
    public Optional<Customer> findById(final long id) {
        return customerDao.findById(id);
    }

    @Override
    public Optional<Customer> findByEmail(final String email) {
        return customerDao.findByEmail(email);
    }
}
