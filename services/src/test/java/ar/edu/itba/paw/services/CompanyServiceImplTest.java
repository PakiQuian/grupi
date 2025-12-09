package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.CompanyDao;
import ar.edu.itba.paw.interfaces.exception.CompanyNotFoundException;
import ar.edu.itba.paw.interfaces.service.DocumentService;
import ar.edu.itba.paw.interfaces.service.EmailService;
import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.Document;
import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class CompanyServiceImplTest {

    private static final int COMPANY_ID = 1;
    private static final int DOCUMENT_ID = 1;
    private static final String COMPANY_NAME = "Test Company";
    private static final String ADDRESS = "123 Test St";
    private static final String EMAIL = "company@test.com";
    private static final String PHONE = "123456789";
    private static final String CBU = "1234567890123456789012";

    @InjectMocks
    private CompanyServiceImpl companyService;

    @Mock
    private CompanyDao companyDao;

    @Mock
    private DocumentService documentService;

    @Mock
    private EmailService emailService;

    private Company mockCompany;
    private Document mockDocument;
    private User mockOwner;

    @Before
    public void setUp() {
        Location location = new Location(1, "Test Location");
        mockOwner = new User(1, "owner@test.com", "password", "Owner", "Test", location, false, true, null, null, false, 0, null);
        mockDocument = spy(new Document("test.pdf", "application/pdf", new byte[]{1, 2, 3}, true));
        when(mockDocument.getId()).thenReturn(DOCUMENT_ID);
        mockCompany = spy(new Company(COMPANY_ID, COMPANY_NAME, ADDRESS, EMAIL, PHONE, false, CBU, DOCUMENT_ID, mockOwner));
    }

    @Test
    public void testCreate() {
        when(companyDao.create(anyString(), anyString(), anyString(), anyString(), anyBoolean(), anyString(), anyInt(), any(User.class)))
                .thenReturn(mockCompany);

        Company result = companyService.create(COMPANY_NAME, ADDRESS, EMAIL, PHONE, CBU, mockDocument, mockOwner);

        assertNotNull(result);
        verify(companyDao, times(1)).create(eq(COMPANY_NAME), eq(ADDRESS), eq(EMAIL), eq(PHONE), eq(false), eq(CBU), eq(DOCUMENT_ID), eq(mockOwner));
        verify(emailService, times(1)).sendCompanyRegisterEmail(any(Company.class), any());
    }

    @Test
    public void testEdit() {
        when(companyDao.findById(COMPANY_ID)).thenReturn(Optional.of(mockCompany));

        companyService.edit(COMPANY_ID, "New Address", "newemail@test.com", "987654321", "9876543210987654321098", mockDocument);

        verify(companyDao, times(1)).edit(eq(COMPANY_ID), eq("New Address"), eq("newemail@test.com"), eq("987654321"), eq(false), eq("9876543210987654321098"), eq(DOCUMENT_ID));
    }

    @Test
    public void testEditWithNullDocument() {
        when(companyDao.findById(COMPANY_ID)).thenReturn(Optional.of(mockCompany));
        when(mockCompany.getDocumentId()).thenReturn(DOCUMENT_ID);

        companyService.edit(COMPANY_ID, "New Address", "newemail@test.com", "987654321", CBU, null);

        verify(companyDao, times(1)).edit(eq(COMPANY_ID), eq("New Address"), eq("newemail@test.com"), eq("987654321"), eq(false), eq(CBU), eq(DOCUMENT_ID));
    }

    @Test(expected = CompanyNotFoundException.class)
    public void testEditCompanyNotFound() {
        when(companyDao.findById(COMPANY_ID)).thenReturn(Optional.empty());

        companyService.edit(COMPANY_ID, ADDRESS, EMAIL, PHONE, CBU, mockDocument);
    }

    @Test
    public void testValidate() {
        when(companyDao.findById(COMPANY_ID)).thenReturn(Optional.of(mockCompany));
        when(mockCompany.getAddress()).thenReturn(ADDRESS);
        when(mockCompany.getEmail()).thenReturn(EMAIL);
        when(mockCompany.getPhone()).thenReturn(PHONE);
        when(mockCompany.getCbu()).thenReturn(CBU);
        when(mockCompany.getDocumentId()).thenReturn(DOCUMENT_ID);

        companyService.validate(COMPANY_ID);

        verify(companyDao, times(1)).edit(eq(COMPANY_ID), eq(ADDRESS), eq(EMAIL), eq(PHONE), eq(true), eq(CBU), eq(DOCUMENT_ID));
    }

    @Test(expected = CompanyNotFoundException.class)
    public void testValidateCompanyNotFound() {
        when(companyDao.findById(COMPANY_ID)).thenReturn(Optional.empty());

        companyService.validate(COMPANY_ID);
    }

    @Test
    public void testFindById() {
        when(companyDao.findById(COMPANY_ID)).thenReturn(Optional.of(mockCompany));

        Optional<Company> result = companyService.findById(COMPANY_ID);

        assertTrue(result.isPresent());
        assertEquals(mockCompany, result.get());
    }

    @Test
    public void testFindByIdNotFound() {
        when(companyDao.findById(COMPANY_ID)).thenReturn(Optional.empty());

        Optional<Company> result = companyService.findById(COMPANY_ID);

        assertFalse(result.isPresent());
    }

    @Test
    public void testGetAll() {
        List<Company> companies = Arrays.asList(mockCompany);
        when(companyDao.getAll()).thenReturn(companies);

        List<Company> result = companyService.getAll();

        assertEquals(1, result.size());
        verify(companyDao, times(1)).getAll();
    }

    @Test
    public void testFilter() {
        QueryArguments conditions = new QueryArguments();
        Paginator<Company> mockPaginator = new Paginator<>(new ArrayList<>(), 0, 10, 0);
        when(companyDao.filter(conditions, 0)).thenReturn(mockPaginator);

        Paginator<Company> result = companyService.filter(conditions, 0);

        assertNotNull(result);
        verify(companyDao, times(1)).filter(conditions, 0);
    }

}

