package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.CompanyDao;
import ar.edu.itba.paw.interfaces.service.CompanyService;
import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CompanyServiceImpl implements CompanyService {

    private final CompanyDao companyDao;

    @Autowired
    public CompanyServiceImpl(final CompanyDao companyDao) {
        this.companyDao = companyDao;
    }

    @Transactional
    @Override
    public Company create(final String name, final String address, final String email, final String phone, final String cbu, final int imageId, final User owner) {
        return companyDao.create(name, address, email, phone, cbu, imageId, owner);
    }

    @Transactional
    @Override
    public void edit(final int id, final String address, final String email, final String phone, final String cbu) {
        companyDao.edit(id, address, email, phone, cbu);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Company> findById(final int id) {
        return companyDao.findById(id);
    }

    @Transactional(readOnly = true)
    @Override
    public List<Company> getAll() {
        return companyDao.getAll();
    }

    @Transactional(readOnly = true)
    @Override
    public List<Company> getAllFromRequest(final Integer userId) {
        return companyDao.getAllFromRequest(userId);
    }

}
