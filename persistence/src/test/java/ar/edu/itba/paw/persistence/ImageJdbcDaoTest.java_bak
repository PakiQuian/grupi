//TODO??
////package ar.edu.itba.paw.persistence;
//
//import ar.edu.itba.paw.models.Image;
//import org.junit.Before;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.test.context.ContextConfiguration;
//import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
//import org.springframework.test.jdbc.JdbcTestUtils;
//
//import javax.sql.DataSource;
//
//import java.util.Optional;
//
//import static org.junit.Assert.*;
//
//@RunWith(SpringJUnit4ClassRunner.class)
//@ContextConfiguration(classes = TestConfig.class)
//public class ImageJdbcDaoTest {
//
//    private static final byte[] BYTES = new byte[]{0, 0, 0, 0, 0};
//
//    @Autowired
//    private DataSource ds;
//
//    @Autowired
//    private ImageJdbcDao imageDao;
//
//    private JdbcTemplate jdbcTemplate;
//
//    @Before
//    public void setUp() {
//        jdbcTemplate = new JdbcTemplate(ds);
//        JdbcTestUtils.deleteFromTables(jdbcTemplate, "image");
//    }
//
//    @Test
//    public void testCreate() {
//        final Image image = imageDao.create(BYTES);
//
//        assertNotNull(image);
//        assertArrayEquals(BYTES, image.getBytes());
//        assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "image"));
//    }
//
//    @Test
//    public void testFindById() {
//        final Image image = imageDao.create(BYTES);
//        final Optional<Image> foundImage = imageDao.findById(image.getId());
//
//        assertTrue(foundImage.isPresent());
//        assertEquals(image.getId(), foundImage.get().getId());
//        assertArrayEquals(image.getBytes(), foundImage.get().getBytes());;
//    }
//
//    @Test
//    public void testFindByIdNonExistent() {
//        final Optional<Image> foundImage = imageDao.findById(1);
//
//        assertNotNull(foundImage);
//        assertFalse(foundImage.isPresent());
//    }
//
//    @Test
//    public void testFindByIdNotFoundDifferentId() {
//        final Image image = imageDao.create(BYTES);
//        final Optional<Image> foundImage = imageDao.findById(image.getId() + 1);
//
//        assertNotNull(foundImage);
//        assertFalse(foundImage.isPresent());
//    }
//}
