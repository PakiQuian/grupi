package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.CompanyDao;
import ar.edu.itba.paw.interfaces.CompanyService;
import ar.edu.itba.paw.models.Company;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CompanyServiceImpl implements CompanyService {

    @Autowired
    private CompanyDao companyDao;

    @Override
    public Company create(final String name, final String address, final String email, final String phone) {
        return companyDao.create(name, address, email, phone);
    }

    @Override
    public Optional<Company> findById(final long id) {
        return companyDao.findById(id);
    }

    @Override
    public Optional<Company> findByName(final String name) {
        return companyDao.findByName(name);
    }

    @Override
    public List<Company> getAll() {
        return companyDao.getAll();
    }

}
