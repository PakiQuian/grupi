package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.DocumentDao;
import ar.edu.itba.paw.models.db.Document;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;

@RunWith(MockitoJUnitRunner.class)
public class DocumentServiceImplTest {

    @Mock
    private DocumentDao documentDao;

    @InjectMocks
    private DocumentServiceImpl documentService;

    // Tests for create
    @Test
    public void testCreatePublicDocument() {
        String name = "test.pdf";
        String fileType = "application/pdf";
        byte[] bytes = new byte[]{1, 2, 3, 4, 5};
        boolean isPublic = true;
        Document document = Mockito.mock(Document.class);
        Mockito.when(documentDao.create(name, fileType, bytes, isPublic)).thenReturn(document);

        Document result = documentService.create(name, fileType, bytes, isPublic);

        Assert.assertNotNull(result);
        Assert.assertEquals(document, result);
        Mockito.verify(documentDao, Mockito.times(1)).create(name, fileType, bytes, isPublic);
    }

    @Test
    public void testCreatePrivateDocument() {
        String name = "private.doc";
        String fileType = "application/msword";
        byte[] bytes = new byte[]{10, 20, 30};
        boolean isPublic = false;
        Document document = Mockito.mock(Document.class);
        Mockito.when(documentDao.create(name, fileType, bytes, isPublic)).thenReturn(document);

        Document result = documentService.create(name, fileType, bytes, isPublic);

        Assert.assertNotNull(result);
        Assert.assertEquals(document, result);
        Mockito.verify(documentDao, Mockito.times(1)).create(name, fileType, bytes, isPublic);
    }

    @Test
    public void testCreateWithEmptyBytes() {
        String name = "empty.txt";
        String fileType = "text/plain";
        byte[] bytes = new byte[]{};
        boolean isPublic = true;
        Document document = Mockito.mock(Document.class);
        Mockito.when(documentDao.create(name, fileType, bytes, isPublic)).thenReturn(document);

        Document result = documentService.create(name, fileType, bytes, isPublic);

        Assert.assertNotNull(result);
        Assert.assertEquals(document, result);
        Mockito.verify(documentDao, Mockito.times(1)).create(name, fileType, bytes, isPublic);
    }

    // Tests for delete
    @Test
    public void testDelete() {
        int documentId = 1;
        Mockito.doNothing().when(documentDao).delete(documentId);

        documentService.delete(documentId);

        Mockito.verify(documentDao, Mockito.times(1)).delete(documentId);
    }

    @Test
    public void testDeleteWithDifferentId() {
        int documentId = 42;
        Mockito.doNothing().when(documentDao).delete(documentId);

        documentService.delete(documentId);

        Mockito.verify(documentDao, Mockito.times(1)).delete(documentId);
    }

    // Tests for findById
    @Test
    public void testFindByIdExists() {
        int documentId = 1;
        Document document = Mockito.mock(Document.class);
        Mockito.when(documentDao.findById(documentId)).thenReturn(Optional.of(document));

        Optional<Document> result = documentService.findById(documentId);

        Assert.assertTrue(result.isPresent());
        Assert.assertEquals(document, result.get());
        Mockito.verify(documentDao, Mockito.times(1)).findById(documentId);
    }

    @Test
    public void testFindByIdNotExists() {
        int documentId = 1;
        Mockito.when(documentDao.findById(documentId)).thenReturn(Optional.empty());

        Optional<Document> result = documentService.findById(documentId);

        Assert.assertFalse(result.isPresent());
        Mockito.verify(documentDao, Mockito.times(1)).findById(documentId);
    }

    @Test
    public void testFindByIdWithDifferentId() {
        int documentId = 99;
        Document document = Mockito.mock(Document.class);
        Mockito.when(documentDao.findById(documentId)).thenReturn(Optional.of(document));

        Optional<Document> result = documentService.findById(documentId);

        Assert.assertTrue(result.isPresent());
        Assert.assertEquals(document, result.get());
        Mockito.verify(documentDao, Mockito.times(1)).findById(documentId);
    }
}
