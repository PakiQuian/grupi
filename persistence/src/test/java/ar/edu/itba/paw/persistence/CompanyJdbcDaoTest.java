package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.persistence.dao.CompanyDaoJpa;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.jdbc.JdbcTestUtils;

import javax.sql.DataSource;
import java.util.List;

import static org.junit.Assert.*;

// TODO: reimplementar estos tests
//@RunWith(SpringJUnit4ClassRunner.class)
//@ContextConfiguration(classes = TestConfig.class)
//@Sql(value = "classpath:companies.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
//public class CompanyJdbcDaoTest {
//
//    private static final String NAME = "name";
//    private static final String ADDRESS = "address";
//    private static final String EMAIL = "email";
//    private static final String PHONE = "phone";
//    private static final int IMAGE = 1;
//
//    private static final int FOUND_ID = 1;
//    private static final String FOUND_NAME = "Coca Cola";
//    private static final String FOUND_ADDRESS = "Av. Corrientes 1234";
//    private static final String FOUND_EMAIL = "cocacola@email.com";
//    private static final String FOUND_PHONE = "1234567890";
//    private static final boolean FOUND_ACTIVE = true;
//    private static final int FOUND_IMAGE_ID = 1;
//
//    @Autowired
//    private DataSource ds;
//
//    @Autowired
//    private CompanyDaoJpa companyDao;
//
//    private JdbcTemplate jdbcTemplate;
//
//    @Before
//    public void setUp() {
//        jdbcTemplate = new JdbcTemplate(ds);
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
//        assertEquals(3, JdbcTestUtils.countRowsInTable(jdbcTemplate, "companies"));
//    }
//
//    @Test
//    public void testFindById() {
//        final Company foundCompany = companyDao.findById(FOUND_ID).orElse(null);
//
//        assertNotNull(foundCompany);
//        assertEquals(FOUND_ID, foundCompany.getId());
//        assertEquals(FOUND_NAME, foundCompany.getName());
//        assertEquals(FOUND_ADDRESS, foundCompany.getAddress());
//        assertEquals(FOUND_EMAIL, foundCompany.getEmail());
//        assertEquals(FOUND_PHONE, foundCompany.getPhone());
//        assertEquals(2, JdbcTestUtils.countRowsInTable(jdbcTemplate, "companies"));
//    }
//
//    @Test
//    public void testFindByIdNotFound() {
//        final Company foundCompany = companyDao.findById(100).orElse(null);
//
//        assertNull(foundCompany);
//    }
//
//    @Test
//    public void testFindByIdDifferentId() {
//        final Company company = companyDao.create(NAME, ADDRESS, EMAIL, PHONE, IMAGE);
//        final Company foundCompany = companyDao.findById(FOUND_ID).orElse(null);
//
//        assertNotNull(foundCompany);
//        assertNotEquals(company.getId(), foundCompany.getId());
//    }
//
//    @Test
//    public void testGetAll() {
//        final List<Company> companies = companyDao.getAll();
//
//        assertEquals(2, companies.size());
//        assertEquals(FOUND_ID, companies.getFirst().getId());
//        assertEquals(FOUND_NAME, companies.getFirst().getName());
//        assertEquals(FOUND_ADDRESS, companies.getFirst().getAddress());
//        assertEquals(FOUND_EMAIL, companies.getFirst().getEmail());
//        assertEquals(FOUND_PHONE, companies.getFirst().getPhone());
//        assertEquals(FOUND_ACTIVE, companies.getFirst().isActive());
//    }
//
//}
