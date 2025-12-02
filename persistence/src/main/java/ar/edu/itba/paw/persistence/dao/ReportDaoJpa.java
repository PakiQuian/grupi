package ar.edu.itba.paw.persistence.dao;

import ar.edu.itba.paw.interfaces.dao.ReportDao;
import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.Report;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.persistence.querybuilder.QueryBuilder;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public class ReportDaoJpa implements ReportDao {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Report create(final String description, final Date createdAt, final boolean userReported, final Company company, final User user) {
        final Report report = new Report(description, createdAt, userReported, company, user);
        entityManager.persist(report);
        return report;
    }

    @Override
    public Paginator<Report> filter(final QueryArguments conditions, final int page, final String orderBy, final boolean desc) {
        String queryString = "SELECT id FROM (" +
                "    SELECT id, description, created_at AS createdAt, user_reported as userReported, " +
                "    company_id, user_id FROM reports" +
                ") reports " +
                QueryBuilder.buildWhereQuery(conditions, false) +
                QueryBuilder.buildOrderByQuery(orderBy, desc);
        Query paginatorQuery = entityManager.createNativeQuery(queryString);
        QueryBuilder.setParameters(paginatorQuery, conditions);

        long countResult = paginatorQuery.getResultList().size();

        return getReportPaginator(page, paginatorQuery, (int) countResult, orderBy, desc);
    }

    @Override
    public Optional<Report> findById(final int id) {
        return Optional.ofNullable(entityManager.find(Report.class, id));
    }

    private Paginator<Report> getReportPaginator(final int page, final Query paginatorQuery, final int countResult, final String orderBy, final boolean desc) {
        paginatorQuery.setFirstResult(page * Paginator.DEFAULT_PAGE_SIZE);
        paginatorQuery.setMaxResults(Paginator.DEFAULT_PAGE_SIZE);

        @SuppressWarnings("unchecked")
        List<Integer> paginatedIdsList = paginatorQuery.getResultList();

        String orderedQuery = "from Report where id in :ids_list" + QueryBuilder.buildOrderByQuery(orderBy, desc);
        TypedQuery<Report> query = entityManager.createQuery(orderedQuery, Report.class);
        query.setParameter("ids_list", paginatedIdsList);

        return new Paginator<>(query.getResultList(), page, Paginator.DEFAULT_PAGE_SIZE, countResult);
    }

}
