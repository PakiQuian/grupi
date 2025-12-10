package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.ReportDao;
import ar.edu.itba.paw.interfaces.exception.UserNotFoundException;
import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.Report;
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
import java.util.Date;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class ReportServiceImplTest {

    private static final int REPORT_ID = 1;
    private static final int COMPANY_ID = 1;
    private static final int USER_ID = 1;
    private static final String DESCRIPTION = "Report description";

    @InjectMocks
    private ReportServiceImpl reportService;

    @Mock
    private ReportDao reportDao;

    @Mock
    private UserService userService;

    private Report mockReport;
    private User mockUser;
    private Company mockCompany;

    @Before
    public void setUp() {
        Location location = new Location(1, "Test Location");
        mockUser = new User(USER_ID, "user@test.com", "password", "User", "Test", location, false, true, null, null, false, 0, null);
        User owner = new User(2, "owner@test.com", "password", "Owner", "Test", location, false, true, null, null, false, 0, null);
        mockCompany = new Company(COMPANY_ID, "Company", "Address", "company@test.com", "123456", true, "cbu", 1, owner);
        mockReport = new Report(DESCRIPTION, new Date(), true, mockCompany, mockUser);
    }

    @Test
    public void testCreate() {
        when(userService.findById(USER_ID)).thenReturn(Optional.of(mockUser));
        when(reportDao.create(anyString(), any(Date.class), anyBoolean(), any(Company.class), any(User.class)))
                .thenReturn(mockReport);

        Report result = reportService.create(DESCRIPTION, mockCompany, USER_ID);

        assertNotNull(result);
        verify(reportDao, times(1)).create(eq(DESCRIPTION), any(Date.class), eq(true), eq(mockCompany), eq(mockUser));
    }

    @Test(expected = UserNotFoundException.class)
    public void testCreateUserNotFound() {
        when(userService.findById(USER_ID)).thenReturn(Optional.empty());

        reportService.create(DESCRIPTION, mockCompany, USER_ID);
    }

    @Test
    public void testFindById() {
        when(reportDao.findById(REPORT_ID)).thenReturn(Optional.of(mockReport));

        Optional<Report> result = reportService.findById(REPORT_ID);

        assertTrue(result.isPresent());
        assertEquals(mockReport, result.get());
    }

    @Test
    public void testFilter() {
        QueryArguments conditions = new QueryArguments();
        Paginator<Report> mockPaginator = new Paginator<>(new ArrayList<>(), 0, 10, 0);
        when(reportDao.filter(conditions, 0, "id", false)).thenReturn(mockPaginator);

        Paginator<Report> result = reportService.filter(conditions, 0, "id", false);

        assertNotNull(result);
        verify(reportDao, times(1)).filter(conditions, 0, "id", false);
    }

}

