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
public class RequestDaoJpaTest {

    private static final int NON_EXISTING_REQUEST_ID = 30;

    @Autowired
    private DataSource ds;

    @Autowired
    private RequestDaoJpa requestDao;

    private JdbcTemplate jdbcTemplate;

    @PersistenceContext
    private EntityManager em;

    private User user;
    private Pool pool;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
        Location location = new Location(1, "location1");
        user = new User(3, "email3", "password3", "user3", "user3", location, false, true, "c", null, false, 0, null);
        User owner = new User(1, "email1", "password1", "user1", "user1", location, false, true, "a", null, false, 0, null);
        Company company = new Company(1, "company1", "address1", "companyemail1", "phone1", true, "cbu1", 1, owner);
        Category category = new Category(1, "category1", "icon1");
        Product product = new Product(1, "product1", "description1", 100, 3, company, category);
        pool = new Pool(1, 100, Pool.Status.AVAILABLE, 0, 100, product, location, new Date());
    }

    @Test
    @Rollback
    public void testCreate() {
        final Request request = requestDao.create(15, user, pool);
        em.flush();

        assertNotNull(request);
        assertEquals(7, JdbcTestUtils.countRowsInTable(jdbcTemplate, "requests"));
        assertEquals(15, request.getQuantity());
        assertEquals(Request.Status.PENDING, request.getStatus());
        assertNull(request.getDownPaymentDocumentId());
        assertNull(request.getFinalPaymentDocumentId());
    }

    @Test
    @Rollback
    public void testEdit() {
        requestDao.edit(1, 25, 5, 6);
        em.flush();

        final Optional<Request> updatedRequest = requestDao.findById(1);

        assertTrue(updatedRequest.isPresent());
        assertEquals(25, updatedRequest.get().getQuantity());
        assertEquals(5, updatedRequest.get().getDownPaymentDocumentId().intValue());
        assertEquals(6, updatedRequest.get().getFinalPaymentDocumentId().intValue());
    }

    @Test
    @Rollback
    public void testEditWithNullDocuments() {
        requestDao.edit(1, 30, null, null);
        em.flush();

        final Optional<Request> updatedRequest = requestDao.findById(1);

        assertTrue(updatedRequest.isPresent());
        assertEquals(30, updatedRequest.get().getQuantity());
        assertNull(updatedRequest.get().getDownPaymentDocumentId());
        assertNull(updatedRequest.get().getFinalPaymentDocumentId());
    }

    @Test
    @Rollback
    public void testDelete() {
        final int initialCount = JdbcTestUtils.countRowsInTable(jdbcTemplate, "requests");
        
        requestDao.delete(1);
        em.flush();

        final int finalCount = JdbcTestUtils.countRowsInTable(jdbcTemplate, "requests");
        assertEquals(initialCount - 1, finalCount);
        
        final Optional<Request> deletedRequest = requestDao.findById(1);
        assertFalse(deletedRequest.isPresent());
    }

    @Test
    @Rollback
    public void testSetStatus() {
        requestDao.setStatus(5, Request.Status.ACCEPTED);
        em.flush();

        final Optional<Request> updatedRequest = requestDao.findById(5);

        assertTrue(updatedRequest.isPresent());
        assertEquals(Request.Status.ACCEPTED, updatedRequest.get().getStatus());
    }

    @Test
    @Rollback
    public void testSetStatusToRejected() {
        requestDao.setStatus(5, Request.Status.REJECTED);
        em.flush();

        final Optional<Request> updatedRequest = requestDao.findById(5);

        assertTrue(updatedRequest.isPresent());
        assertEquals(Request.Status.REJECTED, updatedRequest.get().getStatus());
    }

    @Test
    @Rollback
    public void testSetStatusToDelivered() {
        requestDao.setStatus(3, Request.Status.DELIVERED);
        em.flush();

        final Optional<Request> updatedRequest = requestDao.findById(3);

        assertTrue(updatedRequest.isPresent());
        assertEquals(Request.Status.DELIVERED, updatedRequest.get().getStatus());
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
        assertEquals(Request.Status.DELIVERED, request.get().getStatus());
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
        final Optional<Request> request = requestDao.findByUserAndPool(3, 3);

        assertTrue(request.isPresent());
        assertEquals(3, request.get().getUser().getId());
        assertEquals(3, request.get().getPool().getId());
    }

    @Test
    @Rollback
    public void testFindByUserAndPoolNonExisting() {
        final Optional<Request> request = requestDao.findByUserAndPool(1, 1);

        assertFalse(request.isPresent());
    }

    @Test
    @Rollback
    public void testFilter() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("user_id", "3", QueryCondition.EQUALS, false);

        final Paginator<Request> requests = requestDao.filter(conditions, 0, "id", false);

        assertEquals(3, requests.getTotalItems());
        assertEquals(3, requests.getList().size());

        for (Request request : requests.getList()) {
            assertEquals(3, request.getUser().getId());
        }
    }

    @Test
    @Rollback
    public void testFilterByStatus() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("status", "0", QueryCondition.EQUALS, false);

        final Paginator<Request> requests = requestDao.filter(conditions, 0, "id", false);

        assertEquals(2, requests.getTotalItems());
        
        for (Request request : requests.getList()) {
            assertEquals(Request.Status.PENDING, request.getStatus());
        }
    }

    @Test
    @Rollback
    public void testFilterByPool() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("pool_id", "3", QueryCondition.EQUALS, false);

        final Paginator<Request> requests = requestDao.filter(conditions, 0, "id", false);

        assertEquals(2, requests.getTotalItems());
        
        for (Request request : requests.getList()) {
            assertEquals(3, request.getPool().getId());
        }
    }

    @Test
    @Rollback
    public void testDocumentReferences() {
        final Optional<Request> request = requestDao.findById(1);

        assertTrue(request.isPresent());
        assertEquals(3, request.get().getDownPaymentDocumentId().intValue());
        assertEquals(4, request.get().getFinalPaymentDocumentId().intValue());
    }

    @Test
    @Rollback
    public void testRequestWithoutDocuments() {
        final Optional<Request> request = requestDao.findById(5);

        assertTrue(request.isPresent());
        assertNull(request.get().getDownPaymentDocumentId());
        assertNull(request.get().getFinalPaymentDocumentId());
    }

}

