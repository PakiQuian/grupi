package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.CustomerDao;
import ar.edu.itba.paw.interfaces.CustomerService;
import ar.edu.itba.paw.models.Customer;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class CustomerServiceImpl implements CustomerService {

    @Autowired
    private CustomerDao customerDao;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public Customer create(final String email, final String password, final String address) {
        return customerDao.create(email, passwordEncoder.encode(password), address);
    }

    @Override
    public Optional<Customer> findById(final long id) {
        return customerDao.findById(id);
    }

    @Override
    public Optional<Customer> findByEmail(final String email) {
        return customerDao.findByEmail(email);
    }

    @Override
    public void updatePassword(final String email, final String password) {
        customerDao.updatePassword(email, passwordEncoder.encode(password));
    }

}
