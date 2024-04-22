package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.CustomerDao;
import ar.edu.itba.paw.models.Customer;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;

@RunWith(MockitoJUnitRunner.class)
public class CustomerServiceImplTest {

    private final static long ID = 1;
    private final static String EMAIL = "email";
    private final static String ADDRESS = "address";

    @InjectMocks
    private CustomerServiceImpl customerService = new CustomerServiceImpl();

    @Mock
    private CustomerDao mockDao;

    @Test
    public void testCreateCustomer() {
        Mockito.when(mockDao.create(Mockito.eq(EMAIL), Mockito.eq(ADDRESS))).thenReturn(new Customer(ID, EMAIL, ADDRESS));

        Customer maybeCustomer = customerService.create(EMAIL, ADDRESS);

        Assert.assertNotNull(maybeCustomer);
        Assert.assertEquals(ID, maybeCustomer.getId());
        Assert.assertEquals(EMAIL, maybeCustomer.getEmail());
        Assert.assertEquals(ADDRESS, maybeCustomer.getAddress());
    }

    @Test
    public void testFindById() {
        Mockito.when(mockDao.findById(Mockito.eq(ID))).thenReturn(Optional.of(new Customer(ID, EMAIL, ADDRESS)));

        Optional<Customer> maybeCustomer = customerService.findById(ID);

        Assert.assertNotNull(maybeCustomer);
        Assert.assertTrue(maybeCustomer.isPresent());
        Assert.assertEquals(ID, maybeCustomer.get().getId());
        Assert.assertEquals(EMAIL, maybeCustomer.get().getEmail());
        Assert.assertEquals(ADDRESS, maybeCustomer.get().getAddress());
    }

    @Test
    public void testFindByIdNotFound() {
        Mockito.when(mockDao.findById(Mockito.eq(ID))).thenReturn(Optional.empty());

        Optional<Customer> maybeCustomer = customerService.findById(ID);

        Assert.assertNotNull(maybeCustomer);
        Assert.assertFalse(maybeCustomer.isPresent());
    }

    @Test
    public void testFindByEmail() {
        Mockito.when(mockDao.findByEmail(Mockito.eq(EMAIL))).thenReturn(Optional.of(new Customer(ID, EMAIL, ADDRESS)));

        Optional<Customer> maybeCustomer = customerService.findByEmail(EMAIL);

        Assert.assertNotNull(maybeCustomer);
        Assert.assertTrue(maybeCustomer.isPresent());
        Assert.assertEquals(ID, maybeCustomer.get().getId());
        Assert.assertEquals(EMAIL, maybeCustomer.get().getEmail());
        Assert.assertEquals(ADDRESS, maybeCustomer.get().getAddress());
    }

    @Test
    public void testFindByEmailNotFound() {
        Mockito.when(mockDao.findByEmail(Mockito.eq(EMAIL))).thenReturn(Optional.empty());

        Optional<Customer> maybeCustomer = customerService.findByEmail(EMAIL);

        Assert.assertNotNull(maybeCustomer);
        Assert.assertFalse(maybeCustomer.isPresent());
    }
}
