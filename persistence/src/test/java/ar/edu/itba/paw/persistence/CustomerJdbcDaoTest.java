package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Customer;
import ar.edu.itba.paw.persistence.dao.CustomerJdbcDao;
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
public class CustomerJdbcDaoTest {

    private static final String EMAIL = "email@email.com";
    private static final String ADDRESS = "address";

    @Autowired
    private DataSource ds;

    @Autowired
    private CustomerJdbcDao customerDao;

    private JdbcTemplate jdbcTemplate;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
        JdbcTestUtils.deleteFromTables(jdbcTemplate, "customer");
    }

    @Test
    public void testCreate() {
        final Customer customer = customerDao.create(EMAIL, ADDRESS);

        assertNotNull(customer);
        assertEquals(EMAIL, customer.getEmail());
        assertEquals(ADDRESS, customer.getAddress());
        assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "customer"));
    }

    @Test
    public void testFindById() {
        final Customer customer = customerDao.create(EMAIL, ADDRESS);
        final Customer foundCustomer = customerDao.findById(customer.getId()).orElse(null);

        assertNotNull(foundCustomer);
        assertEquals(customer.getId(), foundCustomer.getId());
        assertEquals(customer.getEmail(), foundCustomer.getEmail());
        assertEquals(customer.getAddress(), foundCustomer.getAddress());
    }

    @Test
    public void testFindByIdNotFound() {
        final Customer foundCustomer = customerDao.findById(1).orElse(null);

        assertNull(foundCustomer);
    }

    @Test
    public void testFindByIdNotFoundDifferentId() {
        final Customer customer = customerDao.create(EMAIL, ADDRESS);
        final Customer foundCustomer = customerDao.findById(customer.getId() + 1).orElse(null);

        assertNull(foundCustomer);
    }

    @Test
    public void testFindByEmail() {
        final Customer customer = customerDao.create(EMAIL, ADDRESS);
        final Customer foundCustomer = customerDao.findByEmail(customer.getEmail()).orElse(null);

        assertNotNull(foundCustomer);
        assertEquals(customer.getId(), foundCustomer.getId());
        assertEquals(customer.getEmail(), foundCustomer.getEmail());
        assertEquals(customer.getAddress(), foundCustomer.getAddress());
    }

    @Test
    public void testFindByEmailNotFound() {
        final Customer foundCustomer = customerDao.findByEmail(EMAIL).orElse(null);

        assertNull(foundCustomer);
    }

    @Test
    public void testFindByEmailNotFoundDifferentEmail() {
        customerDao.create(EMAIL, ADDRESS);
        final Customer foundCustomer = customerDao.findByEmail("AAA").orElse(null);

        assertNull(foundCustomer);
    }
}
