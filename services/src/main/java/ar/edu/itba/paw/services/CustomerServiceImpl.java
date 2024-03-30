package ar.edu.itba.paw.services;

import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ar.edu.itba.paw.interfaces.CustomerDao;
import ar.edu.itba.paw.interfaces.CustomerService;
import ar.edu.itba.paw.models.Customer;

@Service
public class CustomerServiceImpl implements CustomerService {

    @Autowired
    private CustomerDao customerDao;

    @Override
    public Customer create(String email, String address) {
        return customerDao.create(email, address);
    }

    @Override
    public Optional<Customer> findById(long id) {
        return customerDao.findById(id);
    }
}
