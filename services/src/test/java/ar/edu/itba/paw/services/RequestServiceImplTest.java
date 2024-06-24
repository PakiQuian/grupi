package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.RequestDao;
import ar.edu.itba.paw.interfaces.exception.RequestNotFoundException;
import ar.edu.itba.paw.models.db.Request;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;

@RunWith(MockitoJUnitRunner.class)
public class RequestServiceImplTest {

    private final static int ID = 1;
    private final static int QUANTITY = 1;
    private final static int USER_ID = 1;
    private final static int POOL_ID = 1;
    private final static int STATUS = 0;

    @InjectMocks
    private RequestServiceImpl requestService;

    @Mock
    private RequestDao mockDao;

    @Test(expected = RequestNotFoundException.class)
    public void testEditException() {
        Mockito.when(mockDao.findById(ID)).thenReturn(Optional.empty());
        requestService.edit(ID, QUANTITY);
    }

    @Test(expected = RequestNotFoundException.class)
    public void testUploadDownPaymentReceiptException() {
        Mockito.when(mockDao.findById(ID)).thenReturn(Optional.empty());
        requestService.uploadDownPaymentReceipt(ID, null, null, null);
    }

    @Test(expected = RequestNotFoundException.class)
    public void testUploadFinalPaymentReceiptException() {
        Mockito.when(mockDao.findById(ID)).thenReturn(Optional.empty());
        requestService.uploadFinalPaymentReceipt(ID, null, null, null);
    }

    @Test(expected = RequestNotFoundException.class)
    public void testDeleteException() {
        Mockito.when(mockDao.findById(ID)).thenReturn(Optional.empty());
        requestService.delete(ID);
    }


    @Test(expected = RequestNotFoundException.class)
    public void testSetStatusException() {
        Mockito.when(mockDao.findById(ID)).thenReturn(Optional.empty());
        requestService.setStatus(ID, Request.Status.ACCEPTED);
    }

}
