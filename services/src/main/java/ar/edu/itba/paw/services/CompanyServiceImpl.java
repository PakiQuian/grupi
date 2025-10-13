package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.CompanyDao;
import ar.edu.itba.paw.interfaces.exception.CompanyNotFoundException;
import ar.edu.itba.paw.interfaces.service.CompanyService;
import ar.edu.itba.paw.interfaces.service.EmailService;
import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CompanyServiceImpl implements CompanyService {

    private final CompanyDao companyDao;

    private final EmailService emailService;

    @Autowired
    public CompanyServiceImpl(final CompanyDao companyDao, final EmailService emailService) {
        this.companyDao = companyDao;
        this.emailService = emailService;
    }

    @Transactional
    @Override
    public Company create(
            final String name,
            final String address,
            final String email,
            final String phone,
            final String cbu,
            final Integer documentId,
            final User owner
    ) {
        final Company company = companyDao.create(name, address, email, phone, false, cbu, documentId, owner);
        emailService.sendCompanyRegisterEmail(company, LocaleContextHolder.getLocale());
        return company;
    }

    @Transactional
    @Override
    public void edit(final int id, final String address, final String email, final String phone, final String cbu) {
        Company company = companyDao.findById(id).orElseThrow(CompanyNotFoundException::new);
        companyDao.edit(id, address, email, phone, company.isValidated(), cbu);
    }

    @Transactional
    @Override
    public void validate(final int id){
        Company company = companyDao.findById(id).orElseThrow(CompanyNotFoundException::new);
        companyDao.edit(id, company.getAddress(), company.getEmail(), company.getPhone(), true, company.getCbu());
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

    @Transactional(readOnly = true)
    @Override
    public Paginator<Company> filter(final QueryArguments conditions, final int page) {
        return companyDao.filter(conditions, page);
    }

}
