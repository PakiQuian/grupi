package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.db.*;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.models.querybuilder.QueryCondition;
import ar.edu.itba.paw.persistence.config.TestConfig;
import ar.edu.itba.paw.persistence.dao.CompanyDaoJpa;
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

import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
@Transactional
public class CompanyJdbcDaoTest {

    private static final int NON_EXISTING_COMPANY_ID = 30;

    @Autowired
    private DataSource ds;

    @Autowired
    private CompanyDaoJpa companyDao;

    private JdbcTemplate jdbcTemplate;

    @PersistenceContext
    private EntityManager em;

    private User user;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
        user = new User(3, "email3", "password3", "user3", "user3", new Location(3, "location3"), true, "c", false, 0, null);
    }

    @Test
    @Rollback
    public void testCreate() {
        final Company company = companyDao.create("company1", "address1", "companyemail1", "phone1", true, "cbu1", 1, user);
        em.flush();

        assertNotNull(company);
        assertEquals(3, JdbcTestUtils.countRowsInTable(jdbcTemplate, "companies"));
    }

    @Test
    @Rollback
    public void testEdit() {
        companyDao.edit(1, "address1", "companyemail1", "phone1", true, "cbu1");
        em.flush();

        final Company company = companyDao.findById(1).orElseThrow();
        assertEquals("address1", company.getAddress());
        assertEquals("companyemail1", company.getEmail());
        assertEquals("phone1", company.getPhone());
        assertTrue(company.isValidated());
        assertEquals("cbu1", company.getCbu());
    }

    @Test
    @Rollback
    public void testFindById() {
        final Optional<Company> company = companyDao.findById(1);

        assertTrue(company.isPresent());
        assertEquals(1, company.get().getId());
        assertEquals("company1", company.get().getName());
        assertEquals("address1", company.get().getAddress());
        assertEquals("companyemail1", company.get().getEmail());
        assertEquals("phone1", company.get().getPhone());
        assertTrue(company.get().isValidated());
        assertEquals("cbu1", company.get().getCbu());
        assertNotNull(company.get().getDocumentId());
        assertEquals(1, company.get().getOwner().getId());
    }

    @Test
    @Rollback
    public void testFindByIdNonExisting() {
        final Optional<Company> company = companyDao.findById(NON_EXISTING_COMPANY_ID);
        assertFalse(company.isPresent());
    }

    @Test
    @Rollback
    public void testGetAll() {
        final List<Company> companies = companyDao.getAll();
        assertEquals(2, companies.size());
    }

    @Test
    @Rollback
    public void testGetAllFromRequest() {
        final List<Company> companies = companyDao.getAllFromRequest(3);
        assertEquals(1, companies.size());
    }

    @Test
    @Rollback
    public void testFilter() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("name", "company1", QueryCondition.ILIKE, false);

        final Paginator<Company> companies = companyDao.filter(conditions, 0);

        assertEquals(1, companies.getTotalItems());
        assertEquals(1, companies.getList().size());

        final Company company = companies.getList().getFirst();

        assertEquals(1, company.getId());
        assertEquals("company1", company.getName());
        assertEquals("address1", company.getAddress());
        assertEquals("companyemail1", company.getEmail());
        assertEquals("phone1", company.getPhone());
        assertTrue(company.isValidated());
        assertEquals("cbu1", company.getCbu());
        assertNotNull(company.getDocumentId());
        assertEquals(1, company.getOwner().getId());
    }

}
