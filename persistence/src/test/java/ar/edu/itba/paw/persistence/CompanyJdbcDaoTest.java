package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Company;
import ar.edu.itba.paw.persistence.dao.CompanyJdbcDao;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.jdbc.JdbcTestUtils;

import javax.sql.DataSource;

import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
public class CompanyJdbcDaoTest {

    private static final String NAME = "name";
    private static final String ADDRESS = "address";
    private static final String EMAIL = "email";
    private static final String PHONE = "phone";

    @Autowired
    private DataSource ds;

    @Autowired
    private CompanyJdbcDao companyDao;

    private JdbcTemplate jdbcTemplate;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
        JdbcTestUtils.deleteFromTables(jdbcTemplate, "company");
    }

    @Test
    public void testCreate() {
        final Company company = companyDao.create(NAME, ADDRESS, EMAIL, PHONE);

        assertNotNull(company);
        assertEquals(NAME, company.getName());
        assertEquals(ADDRESS, company.getAddress());
        assertEquals(EMAIL, company.getEmail());
        assertEquals(PHONE, company.getPhone());
        assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "company"));
    }

    @Test
    public void testFindById() {
        final Company company = companyDao.create(NAME, ADDRESS, EMAIL, PHONE);
        final Company foundCompany = companyDao.findById(company.getId()).orElse(null);

        assertNotNull(foundCompany);
        assertEquals(company.getId(), foundCompany.getId());
        assertEquals(company.getName(), foundCompany.getName());
        assertEquals(company.getAddress(), foundCompany.getAddress());
        assertEquals(company.getEmail(), foundCompany.getEmail());
        assertEquals(company.getPhone(), foundCompany.getPhone());
        assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "company"));
    }

    @Test
    public void testFindByIdNotFound() {
        final Company foundCompany = companyDao.findById(1).orElse(null);

        assertNull(foundCompany);
    }

    @Test
    public void testFindByIdNotFoundDifferentId() {
        final Company company = companyDao.create(NAME, ADDRESS, EMAIL, PHONE);
        final Company foundCompany = companyDao.findById(company.getId() + 1).orElse(null);

        assertNull(foundCompany);
    }

    @Test
    public void testFindByName() {
        final Company company = companyDao.create(NAME, ADDRESS, EMAIL, PHONE);
        final Company foundCompany = companyDao.findByName(NAME).orElse(null);

        assertNotNull(foundCompany);
        assertEquals(company.getId(), foundCompany.getId());
        assertEquals(company.getName(), foundCompany.getName());
        assertEquals(company.getAddress(), foundCompany.getAddress());
        assertEquals(company.getEmail(), foundCompany.getEmail());
        assertEquals(company.getPhone(), foundCompany.getPhone());
        assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "company"));
    }

    @Test
    public void testFindByNameNotFound() {
        final Company foundCompany = companyDao.findByName(NAME).orElse(null);

        assertNull(foundCompany);
    }

    @Test
    public void testFindByNameNotFoundDifferentName() {
        companyDao.create(NAME, ADDRESS, EMAIL, PHONE);
        final Company foundCompany = companyDao.findByName("AAA").orElse(null);

        assertNull(foundCompany);
    }
}
