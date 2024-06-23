package ar.edu.itba.paw.persistence.dao;

import ar.edu.itba.paw.interfaces.dao.ReportDao;
import ar.edu.itba.paw.interfaces.dao.UserDao;
import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.Location;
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
    public Report create(final String description, final Date createdAt, final boolean userReported, final Company company, final User user){
        final Report report = new Report(description, createdAt, userReported, company, user);
        entityManager.persist(report);
        return report;
    }

}
