package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.Report;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.models.querybuilder.QueryCondition;
import ar.edu.itba.paw.persistence.config.TestConfig;
import ar.edu.itba.paw.persistence.dao.ReportDaoJpa;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.jdbc.JdbcTestUtils;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.sql.DataSource;
import javax.transaction.Transactional;
import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
@Transactional
public class ReportJdbcDaoTest {

    private static final int NON_EXISTING_REPORT_ID = 30;

    @Autowired
    private DataSource ds;

    @Autowired
    private ReportDaoJpa reportDao;

    private JdbcTemplate jdbcTemplate;

    @PersistenceContext
    private EntityManager em;

    private User user;
    private Company company;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
        user = new User(3, "email3", "password3", "user3", "user3", new Location(3, "location3"), true, "c", false, 0, null);
        company = new Company(1, "company1", "address1", "companyemail1", "phone1", true, "cbu1", 1, new User(1, "email1", "password1", "user1", "user1", new Location(1, "location1"), true, "a", false, 0, null));
    }

    @Test
    @Rollback
    public void testCreate() {
        final Report report = reportDao.create("description3", new Date(), true, company, user);
        em.flush();

        assertNotNull(report);
        assertEquals(3, JdbcTestUtils.countRowsInTable(jdbcTemplate, "reports"));
    }

    @Test
    @Rollback
    public void testFilter() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("user_id", 3, QueryCondition.EQUALS, false);

        final Paginator<Report> paginator = reportDao.filter(conditions, 0, "id", false);

        assertEquals(1, paginator.getTotalItems());
        assertEquals(1, paginator.getList().size());

        final Report report = paginator.getList().getFirst();

        assertEquals(1, report.getId());
        assertEquals("description1", report.getDescription());
        assertEquals(1, report.getCompany().getId());
        assertEquals(3, report.getUser().getId());
    }

}
