package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.PoolDao;
import ar.edu.itba.paw.interfaces.exception.PoolNotFoundException;
import ar.edu.itba.paw.models.db.Pool;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;

@RunWith(MockitoJUnitRunner.class)
public class PoolServiceImplTest {

    private static final int ID = 1;

    @InjectMocks
    private PoolServiceImpl poolService;

    @Mock
    private PoolDao mockDao;

    @Test(expected = PoolNotFoundException.class)
    public void testCopyPoolException() {
        Mockito.when(mockDao.findById(ID)).thenReturn(Optional.empty());
        poolService.copy(ID);
    }

    @Test(expected = PoolNotFoundException.class)
    public void testDeleteException() {
        Mockito.when(mockDao.findById(ID)).thenReturn(Optional.empty());
        poolService.delete(ID);
    }

    @Test(expected = PoolNotFoundException.class)
    public void testSetStatusException() {
        Mockito.when(mockDao.findById(ID)).thenReturn(Optional.empty());
        poolService.setStatus(ID, Pool.Status.AVAILABLE);
    }
}
