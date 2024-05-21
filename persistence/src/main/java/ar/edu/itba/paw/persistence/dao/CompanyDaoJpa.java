package ar.edu.itba.paw.persistence.dao;

import ar.edu.itba.paw.interfaces.dao.CompanyDao;
import ar.edu.itba.paw.models.db.Company;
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
    public Company create(String name, String address, String email, String phone, int imageId, User owner) {
        final Company company = new Company(name, address, email, phone, false, imageId, owner);
        entityManager.persist(company);
        return company;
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
