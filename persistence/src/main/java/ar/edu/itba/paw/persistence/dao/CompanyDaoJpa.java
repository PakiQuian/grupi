package ar.edu.itba.paw.persistence.dao;

import ar.edu.itba.paw.interfaces.dao.CompanyDao;
import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.User;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;

@Repository
public class CompanyDaoJpa implements CompanyDao {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Company create(final String name, final String address, final String email, final String phone, final String cbu, final int imageId, final User owner) {
        final Company company = new Company(name, address, email, phone, true, cbu, imageId, owner);
        entityManager.persist(company);
        return company;
    }

    @Override
    public void edit(final int id, final String address, final String email, final String phone, final String cbu) {
        Company company = entityManager.find(Company.class, id);
        company.setAddress(address);
        company.setEmail(email);
        company.setPhone(phone);
        company.setCbu(cbu);
        entityManager.merge(company);
    }

    @Override
    public Optional<Company> findById(int id) {
        return Optional.ofNullable(entityManager.find(Company.class, id));
    }

    @Override
    public List<Company> getAll() {
        return entityManager.createQuery("from Company", Company.class).getResultList();
    }

}
