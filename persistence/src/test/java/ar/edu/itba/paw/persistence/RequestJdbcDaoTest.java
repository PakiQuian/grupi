package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.db.*;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.models.querybuilder.QueryCondition;
import ar.edu.itba.paw.persistence.config.TestConfig;
import ar.edu.itba.paw.persistence.dao.RequestDaoJpa;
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

import java.util.Optional;

import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
@Transactional
public class RequestJdbcDaoTest {

    private static final int NON_EXISTING_REQUEST_ID = 30;

    @Autowired
    private DataSource ds;

    @Autowired
    private RequestDaoJpa requestDao;

    private JdbcTemplate jdbcTemplate;

    @PersistenceContext
    private EntityManager em;

    private User user;
    private Company company;
    private Product product;
    private Pool pool;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
        user = new User(3, "email3", "password3", "user3", "user3", new Location(3, "location3"), true, "c", false, 0, null);
        company = new Company(1, "company1", "address1", "companyemail1", "phone1", true,"cbu1", 1, user);
        product = new Product(3, "product3", "description3", 300, 1, company, new Category(3, "category3", "icon3"));
        pool = new Pool(1, 100, Pool.Status.AVAILABLE, 10, 20, product, new Location(1, "location1"), null);
    }

    @Test
    @Rollback
    public void testCreate() {
        final Request request = requestDao.create(10, user, pool);
        em.flush();

        assertNotNull(request);
        assertEquals(7, JdbcTestUtils.countRowsInTable(jdbcTemplate, "requests"));
    }

    @Test
    @Rollback
    public void testEdit() {
        requestDao.edit(1, 20, 1, 2);
        em.flush();

        final Optional<Request> request = requestDao.findById(1);

        assertTrue(request.isPresent());
        assertEquals(20, request.get().getQuantity());
        assertNotNull(request.get().getDownPaymentDocumentId());
        assertNotNull(request.get().getFinalPaymentDocumentId());
    }

    @Test
    @Rollback
    public void testDelete() {
        requestDao.delete(1);
        em.flush();

        assertFalse(requestDao.findById(1).isPresent());
    }

    @Test
    @Rollback
    public void testSetStatus() {
        requestDao.setStatus(1, Request.Status.DELIVERED);
        em.flush();

        final Optional<Request> request = requestDao.findById(1);

        assertTrue(request.isPresent());
        assertEquals(Request.Status.DELIVERED, request.get().getStatus());
    }

    @Test
    @Rollback
    public void testFindById() {
        final Optional<Request> request = requestDao.findById(1);

        assertTrue(request.isPresent());
        assertEquals(1, request.get().getId());
        assertEquals(10, request.get().getQuantity());
        assertEquals(3, request.get().getUser().getId());
        assertEquals(3, request.get().getPool().getId());
    }

    @Test
    @Rollback
    public void testFindByIdNonExisting() {
        final Optional<Request> request = requestDao.findById(NON_EXISTING_REQUEST_ID);
        assertFalse(request.isPresent());
    }

    @Test
    @Rollback
    public void testFindByUserAndPool() {
        final Optional<Request> request = requestDao.findByUserAndPool(4, 1);

        assertTrue(request.isPresent());
        assertEquals(6, request.get().getId());
        assertEquals(10, request.get().getQuantity());
        assertNull(request.get().getDownPaymentDocumentId());
        assertNull(request.get().getFinalPaymentDocumentId());
    }

    @Test
    @Rollback
    public void testFilter() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("quantity", 10, QueryCondition.EQUALS, false);

        final Paginator<Request> paginator = requestDao.filter(conditions, 0, "id", false);

        assertEquals(6, paginator.getTotalItems());
        assertEquals(6, paginator.getList().size());

        final Request request = paginator.getList().getFirst();

        assertEquals(1, request.getId());
        assertEquals(10, request.getQuantity());
        assertEquals(3, request.getUser().getId());
        assertEquals(3, request.getPool().getId());
    }

}
