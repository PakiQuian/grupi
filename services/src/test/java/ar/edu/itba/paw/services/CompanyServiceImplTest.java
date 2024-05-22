package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.CompanyDao;
import ar.edu.itba.paw.models.db.Company;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// TODO: reimplementar estos tests
//@RunWith(MockitoJUnitRunner.class)
//public class CompanyServiceImplTest {
//
//    private static final int ID = 1;
//    private static final String NAME = "name";
//    private static final String ADDRESS = "address";
//    private static final String EMAIL = "email@email.com";
//    private static final String PHONE = "012456789";
//    private static final Boolean ACTIVE = false;
//    private static final int IMAGE = 1;
//
//    @InjectMocks
//    private CompanyServiceImpl companyService;
//
//    @Mock
//    private CompanyDao mockDao;
//
//    @Test
//    public void testCreateCompany() {
//        Mockito.when(mockDao.create(Mockito.eq(NAME), Mockito.eq(ADDRESS), Mockito.eq(EMAIL), Mockito.eq(PHONE), Mockito.eq(IMAGE))).thenReturn(new Company(ID, NAME, ADDRESS, EMAIL, PHONE, ACTIVE, IMAGE));
//
//        Company maybeCompany = companyService.create(NAME, ADDRESS, EMAIL, PHONE, IMAGE);
//
//        Assert.assertNotNull(maybeCompany);
//        Assert.assertEquals(ID, maybeCompany.getId());
//        Assert.assertEquals(NAME, maybeCompany.getName());
//        Assert.assertEquals(ADDRESS, maybeCompany.getAddress());
//        Assert.assertEquals(EMAIL, maybeCompany.getEmail());
//        Assert.assertEquals(PHONE, maybeCompany.getPhone());
//    }
//
//    @Test
//    public void testFindById() {
//        Mockito.when(mockDao.findById(Mockito.eq(ID))).thenReturn(Optional.of(new Company(ID, NAME, ADDRESS, EMAIL, PHONE,ACTIVE,IMAGE)));
//
//        Optional<Company> maybeCompany = companyService.findById(ID);
//
//        Assert.assertNotNull(maybeCompany);
//        Assert.assertTrue(maybeCompany.isPresent());
//        Assert.assertEquals(ID, maybeCompany.get().getId());
//        Assert.assertEquals(NAME, maybeCompany.get().getName());
//        Assert.assertEquals(ADDRESS, maybeCompany.get().getAddress());
//        Assert.assertEquals(EMAIL, maybeCompany.get().getEmail());
//        Assert.assertEquals(PHONE, maybeCompany.get().getPhone());
//    }
//
//    @Test
//    public void testFindByIdNotFound() {
//        Mockito.when(mockDao.findById(Mockito.eq(ID))).thenReturn(Optional.empty());
//
//        Optional<Company> maybeCompany = companyService.findById(ID);
//
//        Assert.assertNotNull(maybeCompany);
//        Assert.assertFalse(maybeCompany.isPresent());
//    }
//
//    @Test
//    public void testGetAll() {
//        List<Company> companies = new ArrayList<>();
//        companies.add(new Company(ID, NAME, ADDRESS, EMAIL, PHONE,ACTIVE,IMAGE));
//
//        Mockito.when(mockDao.getAll()).thenReturn(companies);
//
//        List<Company> maybeCompanies = companyService.getAll();
//
//        Assert.assertNotNull(maybeCompanies);
//        Assert.assertEquals(1, maybeCompanies.size());
//        Assert.assertEquals(ID, maybeCompanies.getFirst().getId());
//        Assert.assertEquals(NAME, maybeCompanies.getFirst().getName());
//        Assert.assertEquals(ADDRESS, maybeCompanies.getFirst().getAddress());
//        Assert.assertEquals(EMAIL, maybeCompanies.getFirst().getEmail());
//        Assert.assertEquals(PHONE, maybeCompanies.getFirst().getPhone());
//
//    }
//
//    @Test
//    public void testGetAllEmpty() {
//        List<Company> companies = new ArrayList<>();
//
//        Mockito.when(mockDao.getAll()).thenReturn(companies);
//
//        List<Company> maybeCompanies = companyService.getAll();
//
//        Assert.assertNotNull(maybeCompanies);
//        Assert.assertTrue(maybeCompanies.isEmpty());
//    }
//}
