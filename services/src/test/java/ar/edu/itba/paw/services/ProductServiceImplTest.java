package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.ProductDao;
import ar.edu.itba.paw.interfaces.exception.ProductNotFoundException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;

@RunWith(MockitoJUnitRunner.class)
public class ProductServiceImplTest {

    private static final int ID = 1;
    private static final String NAME = "name";
    private static final String DESCRIPTION = "description";
    private static final double PRICE = 1.0;

    @InjectMocks
    private ProductServiceImpl productService;

    @Mock
    private ProductDao mockDao;

    @Test(expected = ProductNotFoundException.class)
    public void testEditException() {
        Mockito.when(mockDao.findById(ID)).thenReturn(Optional.empty());
        productService.edit(ID, NAME, DESCRIPTION, PRICE, null);
    }

    @Test(expected = ProductNotFoundException.class)
    public void testUploadImageException() {
        Mockito.when(mockDao.findById(ID)).thenReturn(Optional.empty());
        productService.uploadImage(ID, null, null, null);
    }

    @Test(expected = ProductNotFoundException.class)
    public void testDeleteException() {
        Mockito.when(mockDao.findById(ID)).thenReturn(Optional.empty());
        productService.delete(ID);
    }
}
