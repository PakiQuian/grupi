package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.db.Request;
import ar.edu.itba.paw.models.utils.QueryArguments;
import ar.edu.itba.paw.models.utils.QueryCondition;
import ar.edu.itba.paw.persistence.dao.*;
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
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;

// TODO: reimplementar estos tests
//@RunWith(SpringJUnit4ClassRunner.class)
//@ContextConfiguration(classes = TestConfig.class)
//@Sql(value = "classpath:requests.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
//public class RequestJdbcDaoTest {
//
//    private static final int ID = 2;
//    private static final int QUANTITY = 10;
//    private static final int USER_ID = 2;
//    private static final int POOL_ID = 1;
//
//    private static final int FOUND_ID = 1;
//    private static final int FOUND_QUANTITY = 2;
//    private static final int FOUND_USER_ID = 1;
//    private static final int FOUND_POOL_ID = 1;
//    private static final int FOUND_STATUS = 0;
//
//    @Autowired
//    private DataSource ds;
//
//    @Autowired
//    private RequestDaoJpa requestDao;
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
//        final Request request = requestDao.create(QUANTITY, USER_ID, POOL_ID);
//
//        assertNotNull(request);
//        assertEquals(ID, request.getId());
//        assertEquals(QUANTITY, request.getQuantity());
//        assertEquals(2, JdbcTestUtils.countRowsInTable(jdbcTemplate, "requests"));
//    }
//
//    @Test
//    public void testFindById() {
//        final Request request = requestDao.findById(FOUND_ID).orElse(null);
//
//        assertNotNull(request);
//        assertEquals(FOUND_ID, request.getId());
//        assertEquals(FOUND_QUANTITY, request.getQuantity());
//        assertEquals(FOUND_USER_ID, request.getUser().getId());
//        assertEquals(FOUND_POOL_ID, request.getPool().getId());
//        assertEquals(FOUND_STATUS, request.getStatus().ordinal());
//    }
//
//    @Test
//    public void testFindByIdNotFound() {
//        final Optional<Request> maybeRequest = requestDao.findById(100);
//
//        assertNotNull(maybeRequest);
//        assertFalse(maybeRequest.isPresent());
//    }
//
//    @Test
//    public void testGetAll() {
//        final List<Request> foundRequest = requestDao.getAll();
//
//        assertFalse(foundRequest.isEmpty());
//        assertEquals(1, foundRequest.size());
//        assertEquals(FOUND_ID, foundRequest.getFirst().getId());
//        assertEquals(FOUND_QUANTITY, foundRequest.getFirst().getQuantity());
//        assertEquals(FOUND_USER_ID, foundRequest.getFirst().getUser().getId());
//        assertEquals(FOUND_POOL_ID, foundRequest.getFirst().getPool().getId());
//        assertEquals(FOUND_STATUS, foundRequest.getFirst().getStatus().ordinal());
//    }
//
//    @Test
//    public void testFilterByUser() {
//        QueryArguments conditions = new QueryArguments();
//        conditions.put("re.user_id", FOUND_USER_ID, QueryCondition.EQUALS, false);
//
//        final List<Request> foundRequest = requestDao.filter(conditions);
//
//        assertFalse(foundRequest.isEmpty());
//        assertEquals(1, foundRequest.size());
//        assertEquals(FOUND_ID, foundRequest.getFirst().getId());
//        assertEquals(FOUND_QUANTITY, foundRequest.getFirst().getQuantity());
//        assertEquals(FOUND_USER_ID, foundRequest.getFirst().getUser().getId());
//        assertEquals(FOUND_POOL_ID, foundRequest.getFirst().getPool().getId());
//        assertEquals(FOUND_STATUS, foundRequest.getFirst().getStatus().ordinal());
//    }
//
//    @Test
//    public void testFilterByUserEmpty() {
//        QueryArguments conditions = new QueryArguments();
//        conditions.put("re.user_id", USER_ID, QueryCondition.EQUALS, false);
//
//        final List<Request> foundRequest = requestDao.filter(conditions);
//
//        assertTrue(foundRequest.isEmpty());
//    }
//
//}
