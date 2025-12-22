package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.CompanyDao;
import ar.edu.itba.paw.interfaces.exception.CompanyNotFoundException;
import ar.edu.itba.paw.interfaces.exception.DocumentNotFoundException;
import ar.edu.itba.paw.interfaces.exception.InvalidDocumentVisibilityException;
import ar.edu.itba.paw.interfaces.service.DocumentService;
import ar.edu.itba.paw.interfaces.service.EmailService;
import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.Document;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.paginator.Paginator;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.Locale;
import java.util.Optional;

@RunWith(MockitoJUnitRunner.class)
public class CompanyServiceImplTest {

    @Mock
    private CompanyDao companyDao;

    @Mock
    private DocumentService documentService;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private CompanyServiceImpl companyService;

    // Tests for create
    @Test
    public void testCreateCompanySuccessfully() {
        String name = "Test Company";
        String address = "123 Main St";
        String email = "test@company.com";
        String phone = "1234567890";
        String cbu = "0123456789012345678901";
        String imageUri = "/api/documents/1";
        User owner = Mockito.mock(User.class);
        Document image = Mockito.mock(Document.class);
        Company company = Mockito.mock(Company.class);

        Mockito.when(image.isPublic()).thenReturn(true);
        Mockito.when(documentService.findById(1)).thenReturn(Optional.of(image));
        Mockito.when(companyDao.create(name, address, email, phone, false, cbu, image, owner)).thenReturn(company);
        Mockito.doNothing().when(emailService).sendCompanyRegisterEmail(Mockito.any(Company.class), Mockito.any(Locale.class));

        Company result = companyService.create(name, address, email, phone, cbu, imageUri, owner);

        Assert.assertNotNull(result);
        Assert.assertEquals(company, result);
        Mockito.verify(documentService, Mockito.times(1)).findById(1);
        Mockito.verify(companyDao, Mockito.times(1)).create(name, address, email, phone, false, cbu, image, owner);
        Mockito.verify(emailService, Mockito.times(1)).sendCompanyRegisterEmail(Mockito.any(Company.class), Mockito.any(Locale.class));
    }

    @Test
    public void testCreateCompanyWithNonExistentDocument() {
        String name = "Test Company";
        String address = "123 Main St";
        String email = "test@company.com";
        String phone = "1234567890";
        String cbu = "0123456789012345678901";
        String imageUri = "/api/documents/999";
        User owner = Mockito.mock(User.class);

        Mockito.when(documentService.findById(999)).thenReturn(Optional.empty());

        Assert.assertThrows(DocumentNotFoundException.class, () ->
                companyService.create(name, address, email, phone, cbu, imageUri, owner)
        );
        Mockito.verify(documentService, Mockito.times(1)).findById(999);
        Mockito.verify(companyDao, Mockito.never()).create(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.anyBoolean(), Mockito.any(), Mockito.any(), Mockito.any());
    }

    @Test
    public void testCreateCompanyWithPrivateDocument() {
        String name = "Test Company";
        String address = "123 Main St";
        String email = "test@company.com";
        String phone = "1234567890";
        String cbu = "0123456789012345678901";
        String imageUri = "/api/documents/1";
        User owner = Mockito.mock(User.class);
        Document image = Mockito.mock(Document.class);

        Mockito.when(image.isPublic()).thenReturn(false);
        Mockito.when(documentService.findById(1)).thenReturn(Optional.of(image));

        Assert.assertThrows(InvalidDocumentVisibilityException.class, () ->
                companyService.create(name, address, email, phone, cbu, imageUri, owner)
        );
        Mockito.verify(documentService, Mockito.times(1)).findById(1);
        Mockito.verify(companyDao, Mockito.never()).create(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.anyBoolean(), Mockito.any(), Mockito.any(), Mockito.any());
    }

    // Tests for edit
    @Test
    public void testEditCompanySuccessfully() {
        int companyId = 1;
        String newAddress = "456 New St";
        String newEmail = "new@company.com";
        String newPhone = "9876543210";
        String newCbu = "9876543210987654321098";
        String newImageUri = "/api/documents/2";
        Boolean validated = true;

        Company existingCompany = Mockito.mock(Company.class);
        Document newImage = Mockito.mock(Document.class);

        Mockito.when(existingCompany.isValidated()).thenReturn(false);

        Mockito.when(companyDao.findById(companyId)).thenReturn(Optional.of(existingCompany));
        Mockito.when(documentService.findById(2)).thenReturn(Optional.of(newImage));
        Mockito.when(newImage.isPublic()).thenReturn(true);
        Mockito.doNothing().when(companyDao).edit(companyId, newAddress, newEmail, newPhone, true, newCbu, newImage);

        companyService.edit(companyId, newAddress, newEmail, newPhone, newCbu, newImageUri, validated);

        Mockito.verify(companyDao, Mockito.times(1)).findById(companyId);
        Mockito.verify(documentService, Mockito.times(1)).findById(2);
        Mockito.verify(companyDao, Mockito.times(1)).edit(companyId, newAddress, newEmail, newPhone, true, newCbu, newImage);
    }

    @Test
    public void testEditCompanyWithNullFields() {
        int companyId = 1;
        Company existingCompany = Mockito.mock(Company.class);
        Document existingImage = Mockito.mock(Document.class);

        Mockito.when(existingCompany.getAddress()).thenReturn("Old Address");
        Mockito.when(existingCompany.getEmail()).thenReturn("old@company.com");
        Mockito.when(existingCompany.getPhone()).thenReturn("1111111111");
        Mockito.when(existingCompany.getCbu()).thenReturn("1111111111111111111111");
        Mockito.when(existingCompany.isValidated()).thenReturn(false);
        Mockito.when(existingCompany.getImage()).thenReturn(existingImage);

        Mockito.when(companyDao.findById(companyId)).thenReturn(Optional.of(existingCompany));
        Mockito.doNothing().when(companyDao).edit(companyId, "Old Address", "old@company.com", "1111111111", false, "1111111111111111111111", existingImage);

        companyService.edit(companyId, null, null, null, null, null, null);

        Mockito.verify(companyDao, Mockito.times(1)).edit(companyId, "Old Address", "old@company.com", "1111111111", false, "1111111111111111111111", existingImage);
    }

    @Test
    public void testEditNonExistentCompany() {
        int companyId = 999;
        Mockito.when(companyDao.findById(companyId)).thenReturn(Optional.empty());

        Assert.assertThrows(CompanyNotFoundException.class, () ->
                companyService.edit(companyId, "address", "email", "phone", "cbu", null, null)
        );
        Mockito.verify(companyDao, Mockito.times(1)).findById(companyId);
    }

    @Test
    public void testEditWithPrivateDocument() {
        int companyId = 1;
        String newImageUri = "/api/documents/2";
        Company existingCompany = Mockito.mock(Company.class);
        Document newImage = Mockito.mock(Document.class);


        Mockito.when(companyDao.findById(companyId)).thenReturn(Optional.of(existingCompany));
        Mockito.when(documentService.findById(2)).thenReturn(Optional.of(newImage));
        Mockito.when(newImage.isPublic()).thenReturn(false);

        Assert.assertThrows(InvalidDocumentVisibilityException.class, () ->
                companyService.edit(companyId, null, null, null, null, newImageUri, null)
        );
    }

    // Tests for findById
    @Test
    public void testFindByIdExists() {
        int companyId = 1;
        Company company = Mockito.mock(Company.class);
        Mockito.when(companyDao.findById(companyId)).thenReturn(Optional.of(company));

        Optional<Company> result = companyService.findById(companyId);

        Assert.assertTrue(result.isPresent());
        Assert.assertEquals(company, result.get());
        Mockito.verify(companyDao, Mockito.times(1)).findById(companyId);
    }

    @Test
    public void testFindByIdNotExists() {
        int companyId = 999;
        Mockito.when(companyDao.findById(companyId)).thenReturn(Optional.empty());

        Optional<Company> result = companyService.findById(companyId);

        Assert.assertFalse(result.isPresent());
        Mockito.verify(companyDao, Mockito.times(1)).findById(companyId);
    }

    // Tests for filter
    @Test
    public void testFilterWithAllParameters() {
        String search = "test";
        Integer ownerId = 1;
        Boolean validated = true;
        int page = 0;
        Company company = Mockito.mock(Company.class);
        Paginator<Company> paginator = new Paginator<>(Collections.singletonList(company), page, 12, 1);

        Mockito.when(companyDao.filter(search, ownerId, validated, page)).thenReturn(paginator);

        Paginator<Company> result = companyService.filter(search, ownerId, validated, page);

        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.getList().size());
        Assert.assertEquals(company, result.getList().getFirst());
        Mockito.verify(companyDao, Mockito.times(1)).filter(search, ownerId, validated, page);
    }

    @Test
    public void testFilterWithNullParameters() {
        int page = 0;
        Paginator<Company> paginator = new Paginator<>();

        Mockito.when(companyDao.filter(null, null, null, page)).thenReturn(paginator);

        Paginator<Company> result = companyService.filter(null, null, null, page);

        Assert.assertNotNull(result);
        Assert.assertEquals(0, result.getList().size());
        Mockito.verify(companyDao, Mockito.times(1)).filter(null, null, null, page);
    }

    @Test
    public void testFilterWithMultipleResults() {
        String search = "company";
        int page = 0;
        Company company1 = Mockito.mock(Company.class);
        Company company2 = Mockito.mock(Company.class);
        Company company3 = Mockito.mock(Company.class);
        Paginator<Company> paginator = new Paginator<>(Arrays.asList(company1, company2, company3), page, 12, 3);

        Mockito.when(companyDao.filter(search, null, null, page)).thenReturn(paginator);

        Paginator<Company> result = companyService.filter(search, null, null, page);

        Assert.assertNotNull(result);
        Assert.assertEquals(3, result.getList().size());
        Mockito.verify(companyDao, Mockito.times(1)).filter(search, null, null, page);
    }

    // Tests for isSameImage
    @Test
    public void testIsSameImageWhenMatches() {
        int companyId = 1;
        int documentId = 5;
        String imageUri = "/api/documents/5";
        Company company = Mockito.mock(Company.class);
        Document image = Mockito.mock(Document.class);

        Mockito.when(companyDao.findById(companyId)).thenReturn(Optional.of(company));
        Mockito.when(company.getImage()).thenReturn(image);
        Mockito.when(image.getId()).thenReturn(documentId);

        boolean result = companyService.isSameImage(companyId, imageUri);

        Assert.assertTrue(result);
        Mockito.verify(companyDao, Mockito.times(1)).findById(companyId);
    }

    @Test
    public void testIsSameImageWhenDoesNotMatch() {
        int companyId = 1;
        int documentId = 5;
        String imageUri = "/api/documents/10";
        Company company = Mockito.mock(Company.class);
        Document image = Mockito.mock(Document.class);

        Mockito.when(companyDao.findById(companyId)).thenReturn(Optional.of(company));
        Mockito.when(company.getImage()).thenReturn(image);
        Mockito.when(image.getId()).thenReturn(documentId);

        boolean result = companyService.isSameImage(companyId, imageUri);

        Assert.assertFalse(result);
        Mockito.verify(companyDao, Mockito.times(1)).findById(companyId);
    }

    @Test
    public void testIsSameImageWhenCompanyNotFound() {
        int companyId = 999;
        String imageUri = "/api/documents/5";

        Mockito.when(companyDao.findById(companyId)).thenReturn(Optional.empty());

        boolean result = companyService.isSameImage(companyId, imageUri);

        Assert.assertFalse(result);
        Mockito.verify(companyDao, Mockito.times(1)).findById(companyId);
    }

    @Test
    public void testIsSameImageBothNull() {
        int companyId = 1;
        Company company = Mockito.mock(Company.class);

        Mockito.when(companyDao.findById(companyId)).thenReturn(Optional.of(company));
        Mockito.when(company.getImage()).thenReturn(null);

        boolean result = companyService.isSameImage(companyId, null);

        Assert.assertTrue(result);
    }

    @Test
    public void testIsSameImageBothEmpty() {
        int companyId = 1;
        Company company = Mockito.mock(Company.class);

        Mockito.when(companyDao.findById(companyId)).thenReturn(Optional.of(company));
        Mockito.when(company.getImage()).thenReturn(null);

        boolean result = companyService.isSameImage(companyId, "");

        Assert.assertTrue(result);
    }

    @Test
    public void testIsSameImageImageNullButUriProvided() {
        int companyId = 1;
        String imageUri = "/api/documents/5";
        Company company = Mockito.mock(Company.class);

        Mockito.when(companyDao.findById(companyId)).thenReturn(Optional.of(company));
        Mockito.when(company.getImage()).thenReturn(null);

        boolean result = companyService.isSameImage(companyId, imageUri);

        Assert.assertFalse(result);
    }

    @Test
    public void testIsSameImageUriNullButImageExists() {
        int companyId = 1;
        Company company = Mockito.mock(Company.class);
        Document image = Mockito.mock(Document.class);

        Mockito.when(companyDao.findById(companyId)).thenReturn(Optional.of(company));
        Mockito.when(company.getImage()).thenReturn(image);

        boolean result = companyService.isSameImage(companyId, null);

        Assert.assertFalse(result);
    }

    @Test
    public void testIsSameImageWithInvalidUri() {
        int companyId = 1;
        String imageUri = "/api/documents/invalid";
        Company company = Mockito.mock(Company.class);
        Document image = Mockito.mock(Document.class);

        Mockito.when(companyDao.findById(companyId)).thenReturn(Optional.of(company));
        Mockito.when(company.getImage()).thenReturn(image);

        boolean result = companyService.isSameImage(companyId, imageUri);

        Assert.assertFalse(result);
    }
}
