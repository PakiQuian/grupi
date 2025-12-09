package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.User;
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
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.sql.DataSource;

import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
@Transactional
public class CompanyDaoJpaTest {

    private static final int NON_EXISTING_COMPANY_ID = 30;

    @Autowired
    private DataSource ds;

    @Autowired
    private CompanyDaoJpa companyDao;

    private JdbcTemplate jdbcTemplate;

    @PersistenceContext
    private EntityManager em;

    private User owner;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
        Location location = new Location(1, "location1");
        owner = new User(1, "email1", "password1", "user1", "user1", location, false, true, "a", null, false, 0, null);
    }

    @Test
    @Rollback
    public void testCreate() {
        final Company company = companyDao.create("company3", "address3", "company3@test.com", "phone3", false, "1234567890123456789012", 1, owner);
        em.flush();

        assertNotNull(company);
        assertEquals(3, JdbcTestUtils.countRowsInTable(jdbcTemplate, "companies"));
        assertEquals("company3", company.getName());
        assertEquals("address3", company.getAddress());
        assertEquals("company3@test.com", company.getEmail());
        assertEquals("phone3", company.getPhone());
        assertFalse(company.isValidated());
        assertEquals("1234567890123456789012", company.getCbu());
        assertEquals(1, company.getDocumentId().intValue());
    }

    @Test
    @Rollback
    public void testCreateValidatedCompany() {
        final Company company = companyDao.create("validatedCompany", "address", "validated@test.com", "123456", true, "1234567890123456789012", 2, owner);
        em.flush();

        assertNotNull(company);
        assertTrue(company.isValidated());
    }

    @Test
    @Rollback
    public void testEdit() {
        companyDao.edit(1, "new_address", "new_email@test.com", "new_phone", true, "9876543210987654321098", 2);
        em.flush();

        final Optional<Company> company = companyDao.findById(1);

        assertTrue(company.isPresent());
        assertEquals(1, company.get().getId());
        assertEquals("company1", company.get().getName()); // Name should not change
        assertEquals("new_address", company.get().getAddress());
        assertEquals("new_email@test.com", company.get().getEmail());
        assertEquals("new_phone", company.get().getPhone());
        assertTrue(company.get().isValidated());
        assertEquals("9876543210987654321098", company.get().getCbu());
        assertEquals(2, company.get().getDocumentId().intValue());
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

        assertNotNull(companies);
        assertEquals(2, companies.size());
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
    }

    @Test
    @Rollback
    public void testFilterByValidated() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("validated", "true", QueryCondition.EQUALS, false);

        final Paginator<Company> companies = companyDao.filter(conditions, 0);

        assertEquals(1, companies.getTotalItems());
        assertEquals(1, companies.getList().size());

        final Company company = companies.getList().getFirst();
        assertTrue(company.isValidated());
    }

    @Test
    @Rollback
    public void testFilterByNotValidated() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("validated", "false", QueryCondition.EQUALS, false);

        final Paginator<Company> companies = companyDao.filter(conditions, 0);

        assertEquals(1, companies.getTotalItems());
        assertEquals(1, companies.getList().size());

        final Company company = companies.getList().getFirst();
        assertFalse(company.isValidated());
    }

    @Test
    @Rollback
    public void testOwnerRelationship() {
        final Optional<Company> company = companyDao.findById(1);

        assertTrue(company.isPresent());
        assertNotNull(company.get().getOwner());
        assertEquals(1, company.get().getOwner().getId());
        assertEquals("email1", company.get().getOwner().getEmail());
    }

}

