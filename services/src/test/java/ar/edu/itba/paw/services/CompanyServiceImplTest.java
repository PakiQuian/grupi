package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.CompanyDao;
import ar.edu.itba.paw.interfaces.exception.CompanyNotFoundException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;

@RunWith(MockitoJUnitRunner.class)
public class CompanyServiceImplTest {

    private static final int ID = 1;
    private static final String ADDRESS = "address";
    private static final String EMAIL = "email@email.com";
    private static final String PHONE = "012456789";
    private static final String CBU = "123456789";

    @InjectMocks
    private CompanyServiceImpl companyService;

    @Mock
    private CompanyDao mockDao;


    @Test(expected = CompanyNotFoundException.class)
    public void testEditException() {
        Mockito.when(mockDao.findById(ID)).thenReturn(Optional.empty());
        companyService.edit(ID, ADDRESS, EMAIL, PHONE, CBU);
    }

    @Test(expected = CompanyNotFoundException.class)
    public void testValidateCompanyException() {
        Mockito.when(mockDao.findById(ID)).thenReturn(Optional.empty());
        companyService.validate(ID);
    }

}
