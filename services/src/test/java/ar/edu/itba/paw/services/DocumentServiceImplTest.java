package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.DocumentDao;
import ar.edu.itba.paw.models.db.Document;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class DocumentServiceImplTest {

    private static final int DOCUMENT_ID = 1;
    private static final String FILE_NAME = "test.pdf";
    private static final String FILE_TYPE = "application/pdf";
    private static final byte[] FILE_BYTES = {1, 2, 3, 4};
    private static final boolean IS_PUBLIC = true;

    @InjectMocks
    private DocumentServiceImpl documentService;

    @Mock
    private DocumentDao documentDao;

    private Document mockDocument;

    @Before
    public void setUp() {
        mockDocument = new Document(FILE_NAME, FILE_TYPE, FILE_BYTES, IS_PUBLIC);
    }

    @Test
    public void testCreate() {
        when(documentDao.create(anyString(), anyString(), any(byte[].class), anyBoolean()))
                .thenReturn(mockDocument);

        Document result = documentService.create(FILE_NAME, FILE_TYPE, FILE_BYTES, IS_PUBLIC);

        assertNotNull(result);
        assertEquals(FILE_NAME, result.getName());
        assertEquals(FILE_TYPE, result.getFileType());
        assertArrayEquals(FILE_BYTES, result.getBytes());
        assertEquals(IS_PUBLIC, result.isPublic());
        verify(documentDao, times(1)).create(FILE_NAME, FILE_TYPE, FILE_BYTES, IS_PUBLIC);
    }

    @Test
    public void testCreatePrivateDocument() {
        Document privateDoc = new Document(FILE_NAME, FILE_TYPE, FILE_BYTES, false);
        when(documentDao.create(anyString(), anyString(), any(byte[].class), anyBoolean()))
                .thenReturn(privateDoc);

        Document result = documentService.create(FILE_NAME, FILE_TYPE, FILE_BYTES, false);

        assertNotNull(result);
        assertFalse(result.isPublic());
        verify(documentDao, times(1)).create(FILE_NAME, FILE_TYPE, FILE_BYTES, false);
    }

    @Test
    public void testDelete() {
        documentService.delete(DOCUMENT_ID);

        verify(documentDao, times(1)).delete(DOCUMENT_ID);
    }

    @Test
    public void testFindById() {
        when(documentDao.findById(DOCUMENT_ID)).thenReturn(Optional.of(mockDocument));

        Optional<Document> result = documentService.findById(DOCUMENT_ID);

        assertTrue(result.isPresent());
        assertEquals(mockDocument, result.get());
        verify(documentDao, times(1)).findById(DOCUMENT_ID);
    }

    @Test
    public void testFindByIdNotFound() {
        when(documentDao.findById(DOCUMENT_ID)).thenReturn(Optional.empty());

        Optional<Document> result = documentService.findById(DOCUMENT_ID);

        assertFalse(result.isPresent());
    }

}

