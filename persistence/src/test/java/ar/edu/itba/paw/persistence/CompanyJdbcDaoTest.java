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
import java.util.List;

import static org.junit.Assert.*;

//@RunWith(SpringJUnit4ClassRunner.class)
//@ContextConfiguration(classes = TestConfig.class)
//public class CompanyJdbcDaoTest {
//
//    private static final String NAME = "name";
//    private static final String ADDRESS = "address";
//    private static final String EMAIL = "email";
//    private static final String PHONE = "phone";
//    private static final int IMAGE = 1;
//
//    @Autowired
//    private DataSource ds;
//
//    @Autowired
//    private CompanyJdbcDao companyDao;
//
//    private JdbcTemplate jdbcTemplate;
//
//    @Before
//    public void setUp() {
//        jdbcTemplate = new JdbcTemplate(ds);
//        JdbcTestUtils.deleteFromTables(jdbcTemplate, "companies");
//    }
//
//    @Test
//    public void testCreate() {
//        final Company company = companyDao.create(NAME, ADDRESS, EMAIL, PHONE, IMAGE);
//
//        assertNotNull(company);
//        assertEquals(NAME, company.getName());
//        assertEquals(ADDRESS, company.getAddress());
//        assertEquals(EMAIL, company.getEmail());
//        assertEquals(PHONE, company.getPhone());
//        assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "companies"));
//    }
//
//    @Test
//    public void testFindById() {
//        final Company company = companyDao.create(NAME, ADDRESS, EMAIL, PHONE, IMAGE);
//        final Company foundCompany = companyDao.findById(company.getId()).orElse(null);
//
//        assertNotNull(foundCompany);
//        assertEquals(company.getId(), foundCompany.getId());
//        assertEquals(company.getName(), foundCompany.getName());
//        assertEquals(company.getAddress(), foundCompany.getAddress());
//        assertEquals(company.getEmail(), foundCompany.getEmail());
//        assertEquals(company.getPhone(), foundCompany.getPhone());
//        assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "companies"));
//    }
//
//    @Test
//    public void testFindByIdNotFound() {
//        final Company foundCompany = companyDao.findById(1).orElse(null);
//
//        assertNull(foundCompany);
//    }
//
//    @Test
//    public void testFindByIdNotFoundDifferentId() {
//        final Company company = companyDao.create(NAME, ADDRESS, EMAIL, PHONE, IMAGE);
//        final Company foundCompany = companyDao.findById(company.getId() + 1).orElse(null);
//
//        assertNull(foundCompany);
//    }
//
//    @Test
//    public void testGetAll() {
//        final Company company1 = companyDao.create(NAME, ADDRESS, EMAIL, PHONE, IMAGE);
//        final Company company2 = companyDao.create(NAME + "2", ADDRESS, EMAIL, PHONE, IMAGE);
//
//        final List<Company> companies = companyDao.getAll();
//
//        assertEquals(2, companies.size());
//        assertEquals(companies.getFirst(), company1);
//        assertEquals(companies.getLast(), company2);
//    }
//
//    @Test
//    public void testGetAllEmpty() {
//        final List<Company> companies = companyDao.getAll();
//
//        assertTrue(companies.isEmpty());
//    }
//}
