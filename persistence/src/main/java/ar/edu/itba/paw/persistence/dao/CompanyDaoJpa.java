package ar.edu.itba.paw.persistence.dao;

import ar.edu.itba.paw.interfaces.dao.CompanyDao;
import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.persistence.querybuilder.QueryBuilder;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;

@Repository
public class CompanyDaoJpa implements CompanyDao {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Company create(final String name, final String address, final String email, final String phone, final boolean validated, final String cbu, final int documentId, final User owner) {
        final Company company = new Company(name, address, email, phone, validated, cbu, documentId, owner);
        entityManager.persist(company);
        return company;
    }

    @Override
    public void edit(final int id, final String address, final String email, final String phone, final boolean validated, final String cbu) {
        Company company = entityManager.find(Company.class, id);
        company.setAddress(address);
        company.setEmail(email);
        company.setPhone(phone);
        company.setValidated(validated);
        company.setCbu(cbu);
    }

    @Override
    public Optional<Company> findById(int id) {
        return Optional.ofNullable(entityManager.find(Company.class, id));
    }

    @Override
    public List<Company> getAll() {
        return entityManager.createQuery("from Company", Company.class).getResultList();
    }

    @Override
    public List<Company> getAllFromRequest(final Integer userId) {
        String queryString = "from Company c where exists (from Request r where r.pool.product.company.id = c.id" +
                (userId != null ? " and r.user.id = :userId" : "") + ") " +
                "order by name";
        TypedQuery<Company> query = entityManager.createQuery(queryString, Company.class);
        if (userId != null) {
            query.setParameter("userId", userId);
        }
        return query.getResultList();
    }

    @Override
    public Paginator<Company> filter(final QueryArguments conditions, final int page) {
        String query = "SELECT id FROM companies " +
                QueryBuilder.buildWhereQuery(conditions, false) +
                " ORDER BY name, email";
        Query paginatorQuery = entityManager.createNativeQuery(query);
        QueryBuilder.setParameters(paginatorQuery, conditions);

        long countResults = paginatorQuery.getResultList().size();

        return getCompanyPaginator(page, paginatorQuery, (int) countResults);
    }

    private Paginator<Company> getCompanyPaginator(final int page, final Query paginatorQuery, final int countResult) {
        paginatorQuery.setFirstResult(page * Paginator.DEFAULT_PAGE_SIZE);
        paginatorQuery.setMaxResults(Paginator.DEFAULT_PAGE_SIZE);

        @SuppressWarnings("unchecked")
        List<Integer> paginatedIdsList = paginatorQuery.getResultList();

        String orderedQuery = "from Company where id in :ids_list order by name, email";
        TypedQuery<Company> query = entityManager.createQuery(orderedQuery, Company.class);
        query.setParameter("ids_list", paginatedIdsList);

        return new Paginator<>(query.getResultList(), page, Paginator.DEFAULT_PAGE_SIZE, countResult);
    }

}
