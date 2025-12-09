package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.db.Document;
import ar.edu.itba.paw.persistence.config.TestConfig;
import ar.edu.itba.paw.persistence.dao.DocumentDaoJpa;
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
import java.util.Optional;

import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
@Transactional
public class DocumentDaoJpaTest {

    private static final int NON_EXISTING_DOCUMENT_ID = 30;

    @Autowired
    private DataSource ds;

    @Autowired
    private DocumentDaoJpa documentDao;

    private JdbcTemplate jdbcTemplate;

    @PersistenceContext
    private EntityManager em;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
    }

    @Test
    @Rollback
    public void testCreate() {
        final byte[] bytes = "test document content".getBytes();
        final Document document = documentDao.create("test.pdf", "application/pdf", bytes, true);
        em.flush();

        assertNotNull(document);
        assertEquals(7, JdbcTestUtils.countRowsInTable(jdbcTemplate, "documents"));
        assertEquals("test.pdf", document.getName());
        assertEquals("application/pdf", document.getFileType());
        assertArrayEquals(bytes, document.getBytes());
        assertTrue(document.isPublic());
    }

    @Test
    @Rollback
    public void testCreatePrivateDocument() {
        final byte[] bytes = "private document content".getBytes();
        final Document document = documentDao.create("private.pdf", "application/pdf", bytes, false);
        em.flush();

        assertNotNull(document);
        assertFalse(document.isPublic());
    }

    @Test
    @Rollback
    public void testCreateImageDocument() {
        final byte[] bytes = new byte[]{(byte)0x89, 0x50, 0x4E, 0x47}; // PNG header
        final Document document = documentDao.create("image.png", "image/png", bytes, true);
        em.flush();

        assertNotNull(document);
        assertEquals("image/png", document.getFileType());
    }

    @Test
    @Rollback
    public void testDelete() {
        final int initialCount = JdbcTestUtils.countRowsInTable(jdbcTemplate, "documents");
        
        documentDao.delete(1);
        em.flush();

        final int finalCount = JdbcTestUtils.countRowsInTable(jdbcTemplate, "documents");
        assertEquals(initialCount - 1, finalCount);
        
        final Optional<Document> deletedDocument = documentDao.findById(1);
        assertFalse(deletedDocument.isPresent());
    }

    @Test
    @Rollback
    public void testFindById() {
        final Optional<Document> document = documentDao.findById(1);

        assertTrue(document.isPresent());
        assertEquals(1, document.get().getId());
        assertEquals("image1", document.get().getName());
        assertEquals("image/png", document.get().getFileType());
        assertNotNull(document.get().getBytes());
    }

    @Test
    @Rollback
    public void testFindByIdNonExisting() {
        final Optional<Document> document = documentDao.findById(NON_EXISTING_DOCUMENT_ID);

        assertFalse(document.isPresent());
    }

    @Test
    @Rollback
    public void testDocumentBytes() {
        final Optional<Document> document = documentDao.findById(1);

        assertTrue(document.isPresent());
        assertNotNull(document.get().getBytes());
        assertTrue(document.get().getBytes().length > 0);
        
        assertEquals("image1", document.get().getName());
        assertEquals("image/png", document.get().getFileType());
    }

    @Test
    @Rollback
    public void testCreateWithEmptyName() {
        final byte[] bytes = "test".getBytes();
        final Document document = documentDao.create("", "text/plain", bytes, true);
        em.flush();

        assertNotNull(document);
        assertEquals("", document.getName());
    }

    @Test
    @Rollback
    public void testCreateWithLongFilename() {
        final byte[] bytes = "test".getBytes();
        final String longName = "a".repeat(200) + ".pdf";
        final Document document = documentDao.create(longName, "application/pdf", bytes, true);
        em.flush();

        assertNotNull(document);
        assertEquals(longName, document.getName());
    }

    @Test
    @Rollback
    public void testMultipleDocuments() {
        final byte[] bytes1 = "document 1".getBytes();
        final byte[] bytes2 = "document 2".getBytes();
        
        final Document doc1 = documentDao.create("doc1.txt", "text/plain", bytes1, true);
        final Document doc2 = documentDao.create("doc2.txt", "text/plain", bytes2, false);
        em.flush();

        assertNotNull(doc1);
        assertNotNull(doc2);
        assertNotEquals(doc1.getId(), doc2.getId());
        assertTrue(doc1.isPublic());
        assertFalse(doc2.isPublic());
    }

    @Test
    @Rollback
    public void testDocumentFileTypes() {
        final byte[] bytes = "test".getBytes();
        
        final Document pdfDoc = documentDao.create("test.pdf", "application/pdf", bytes, true);
        final Document jpegDoc = documentDao.create("test.jpg", "image/jpeg", bytes, true);
        final Document pngDoc = documentDao.create("test.png", "image/png", bytes, true);
        em.flush();

        assertEquals("application/pdf", pdfDoc.getFileType());
        assertEquals("image/jpeg", jpegDoc.getFileType());
        assertEquals("image/png", pngDoc.getFileType());
    }

}

