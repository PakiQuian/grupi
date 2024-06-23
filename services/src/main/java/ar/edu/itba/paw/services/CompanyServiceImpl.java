package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.CompanyDao;
import ar.edu.itba.paw.interfaces.exception.CompanyNotFoundException;
import ar.edu.itba.paw.interfaces.service.CompanyService;
import ar.edu.itba.paw.interfaces.service.DocumentService;
import ar.edu.itba.paw.interfaces.service.EmailService;
import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.Document;
import ar.edu.itba.paw.models.db.Location;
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

    private final UserService userService;
    private final DocumentService documentService;
    private final EmailService emailService;

    @Autowired
    public CompanyServiceImpl(final CompanyDao companyDao, final UserService userService, final DocumentService documentService, final EmailService emailService) {
        this.companyDao = companyDao;
        this.userService = userService;
        this.documentService = documentService;
        this.emailService = emailService;
    }

    @Transactional
    @Override
    public Company create(
            final String email,
            final String password,
            final String firstName,
            final String lastName,
            final Location location,
            final String name,
            final String address,
            final String contactEmail,
            final String phone,
            final String cbu,
            final String imageName,
            final String imageFileType,
            final byte[] imageBytes
    ) {
        final User owner = userService.create(email, password, firstName, lastName, location);
        final Document document = documentService.create(imageName, imageFileType, imageBytes);
        final Company company = companyDao.create(name, address, contactEmail, phone, false, cbu, document.getId(), owner);
        emailService.sendCompanyRegisterEmail(company, LocaleContextHolder.getLocale());
        return company;
    }

    @Transactional
    @Override
    public void edit(final int id, final String address, final String email, final String phone, final String cbu) {
        Company company = companyDao.findById(id).orElseThrow(CompanyNotFoundException::new);
        companyDao.edit(id, address, email, phone, company.getValidated(), cbu);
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
