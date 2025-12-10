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
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.sql.DataSource;
import java.util.Date;
import java.util.Optional;

import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
@Transactional
public class ReportDaoJpaTest {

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
        Location location = new Location(3, "location3");
        user = new User(3, "email3", "password3", "user3", "user3", location, false, true, "c", null, false, 0, null);
        User owner = new User(1, "email1", "password1", "user1", "user1", location, false, true, "a", null, false, 0, null);
        company = new Company(1, "company1", "address1", "companyemail1", "phone1", true, "cbu1", 1, owner);
    }

    @Test
    @Rollback
    public void testCreate() {
        final Date now = new Date();
        final Report report = reportDao.create("This is a test report", now, true, company, user);
        em.flush();

        assertNotNull(report);
        assertEquals(3, JdbcTestUtils.countRowsInTable(jdbcTemplate, "reports"));
        assertEquals("This is a test report", report.getDescription());
        assertTrue(report.isUserReported());
        assertEquals(1, report.getCompany().getId());
        assertEquals(3, report.getUser().getId());
        assertNotNull(report.getCreatedAt());
    }

    @Test
    @Rollback
    public void testCreateCompanyReport() {
        final Date now = new Date();
        final Report report = reportDao.create("Reporting a company issue", now, false, company, user);
        em.flush();

        assertNotNull(report);
        assertFalse(report.isUserReported());
        assertEquals("Reporting a company issue", report.getDescription());
    }

    @Test
    @Rollback
    public void testFindById() {
        final Optional<Report> report = reportDao.findById(1);

        assertTrue(report.isPresent());
        assertEquals(1, report.get().getId());
        assertEquals("description1", report.get().getDescription());
        assertTrue(report.get().isUserReported());
        assertEquals(1, report.get().getCompany().getId());
        assertEquals(3, report.get().getUser().getId());
    }

    @Test
    @Rollback
    public void testFindByIdNonExisting() {
        final Optional<Report> report = reportDao.findById(NON_EXISTING_REPORT_ID);

        assertFalse(report.isPresent());
    }

    @Test
    @Rollback
    public void testFilter() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("userReported", "true", QueryCondition.EQUALS, false);

        final Paginator<Report> reports = reportDao.filter(conditions, 0, "id", false);

        assertEquals(2, reports.getTotalItems());
        assertEquals(2, reports.getList().size());

        for (Report report : reports.getList()) {
            assertTrue(report.isUserReported());
        }
    }

    @Test
    @Rollback
    public void testFilterByCompany() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("company_id", "1", QueryCondition.EQUALS, false);

        final Paginator<Report> reports = reportDao.filter(conditions, 0, "id", false);

        assertEquals(2, reports.getTotalItems());

        for (Report report : reports.getList()) {
            assertEquals(1, report.getCompany().getId());
        }
    }

    @Test
    @Rollback
    public void testFilterByUser() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("user_id", "3", QueryCondition.EQUALS, false);

        final Paginator<Report> reports = reportDao.filter(conditions, 0, "id", false);

        assertEquals(1, reports.getTotalItems());

        final Report report = reports.getList().getFirst();
        assertEquals(3, report.getUser().getId());
    }

    @Test
    @Rollback
    public void testFilterByDescription() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("description", "description1", QueryCondition.ILIKE, false);

        final Paginator<Report> reports = reportDao.filter(conditions, 0, "id", false);

        assertEquals(1, reports.getTotalItems());

        final Report report = reports.getList().getFirst();
        assertTrue(report.getDescription().toLowerCase().contains("description1"));
    }

    @Test
    @Rollback
    public void testFilterOrderByCreatedAt() {
        final QueryArguments conditions = new QueryArguments();

        final Paginator<Report> reportsAsc = reportDao.filter(conditions, 0, "createdAt", false);
        final Paginator<Report> reportsDesc = reportDao.filter(conditions, 0, "createdAt", true);

        assertEquals(2, reportsAsc.getTotalItems());
        assertEquals(2, reportsDesc.getTotalItems());

        // Verify order is different
        assertNotEquals(reportsAsc.getList().getFirst().getId(), reportsDesc.getList().getFirst().getId());
    }

    @Test
    @Rollback
    public void testUserReportedFlag() {
        final Optional<Report> userReport = reportDao.findById(1);

        assertTrue(userReport.isPresent());
        assertTrue(userReport.get().isUserReported());
    }

    @Test
    @Rollback
    public void testMultipleReportsForSameCompany() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("company_id", "1", QueryCondition.EQUALS, false);

        final Paginator<Report> reports = reportDao.filter(conditions, 0, "id", false);

        assertEquals(2, reports.getTotalItems());

        // All reports should be for company 1
        for (Report report : reports.getList()) {
            assertEquals(1, report.getCompany().getId());
        }
    }

}

