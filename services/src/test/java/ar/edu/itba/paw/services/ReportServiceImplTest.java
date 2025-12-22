package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.ReportDao;
import ar.edu.itba.paw.interfaces.exception.UserNotFoundException;
import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.Report;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.paginator.Paginator;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;
import java.util.Date;
import java.util.Optional;

@RunWith(MockitoJUnitRunner.class)
public class ReportServiceImplTest {

    @Mock
    private ReportDao reportDao;

    @Mock
    private UserService userService;

    @InjectMocks
    private ReportServiceImpl reportService;

    // Tests for create
    @Test
    public void testCreateReportSuccessfully() {
        String description = "Test report description";
        Company company = Mockito.mock(Company.class);
        int userId = 10;
        User user = Mockito.mock(User.class);
        Report report = Mockito.mock(Report.class);

        Mockito.when(userService.findById(userId)).thenReturn(Optional.of(user));
        Mockito.when(reportDao.create(Mockito.eq(description), Mockito.any(Date.class), Mockito.eq(true), Mockito.eq(company), Mockito.eq(user)))
                .thenReturn(report);

        Report result = reportService.create(description, company, userId);

        Assert.assertNotNull(result);
        Assert.assertEquals(report, result);
        Mockito.verify(userService, Mockito.times(1)).findById(userId);
        Mockito.verify(reportDao, Mockito.times(1)).create(Mockito.eq(description), Mockito.any(Date.class), Mockito.eq(true), Mockito.eq(company), Mockito.eq(user));
    }

    @Test
    public void testCreateReportWithNonExistentUser() {
        String description = "Test report description";
        Company company = Mockito.mock(Company.class);
        int userId = 999;

        Mockito.when(userService.findById(userId)).thenReturn(Optional.empty());

        Assert.assertThrows(UserNotFoundException.class, () ->
                reportService.create(description, company, userId)
        );
        Mockito.verify(userService, Mockito.times(1)).findById(userId);
        Mockito.verify(reportDao, Mockito.never()).create(Mockito.any(), Mockito.any(), Mockito.anyBoolean(), Mockito.any(), Mockito.any());
    }

    @Test
    public void testCreateReportVerifiesDateIsNotNull() {
        String description = "Test report";
        Company company = Mockito.mock(Company.class);
        int userId = 10;
        User user = Mockito.mock(User.class);
        Report report = Mockito.mock(Report.class);

        ArgumentCaptor<Date> dateCaptor = ArgumentCaptor.forClass(Date.class);

        Mockito.when(userService.findById(userId)).thenReturn(Optional.of(user));
        Mockito.when(reportDao.create(Mockito.eq(description), dateCaptor.capture(), Mockito.eq(true), Mockito.eq(company), Mockito.eq(user)))
                .thenReturn(report);

        reportService.create(description, company, userId);

        Date capturedDate = dateCaptor.getValue();
        Assert.assertNotNull(capturedDate);
    }

    // Tests for filter
    @Test
    public void testFilterWithMultipleReports() {
        int userId = 10;
        int page = 0;
        Report report1 = Mockito.mock(Report.class);
        Report report2 = Mockito.mock(Report.class);
        Paginator<Report> paginator = new Paginator<>(java.util.Arrays.asList(report1, report2), page, 12, 2);

        Mockito.when(reportDao.filter(userId, page)).thenReturn(paginator);

        Paginator<Report> result = reportService.filter(userId, page);

        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.getList().size());
        Assert.assertEquals(report1, result.getList().get(0));
        Assert.assertEquals(report2, result.getList().get(1));
        Mockito.verify(reportDao, Mockito.times(1)).filter(userId, page);
    }

    @Test
    public void testFilterWithEmptyList() {
        int userId = 10;
        int page = 0;
        Paginator<Report> paginator = new Paginator<>();

        Mockito.when(reportDao.filter(userId, page)).thenReturn(paginator);

        Paginator<Report> result = reportService.filter(userId, page);

        Assert.assertNotNull(result);
        Assert.assertEquals(0, result.getList().size());
        Mockito.verify(reportDao, Mockito.times(1)).filter(userId, page);
    }

    @Test
    public void testFilterWithNegativePage() {
        int userId = 10;
        int page = -5;
        Paginator<Report> paginator = new Paginator<>();

        Mockito.when(reportDao.filter(userId, 0)).thenReturn(paginator);

        Paginator<Report> result = reportService.filter(userId, page);

        Assert.assertNotNull(result);
        Mockito.verify(reportDao, Mockito.times(1)).filter(userId, 0);
    }

    @Test
    public void testFilterWithDifferentUser() {
        int userId = 42;
        int page = 1;
        Report report = Mockito.mock(Report.class);
        Paginator<Report> paginator = new Paginator<>(Collections.singletonList(report), page, 12, 1);

        Mockito.when(reportDao.filter(userId, page)).thenReturn(paginator);

        Paginator<Report> result = reportService.filter(userId, page);

        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.getList().size());
        Mockito.verify(reportDao, Mockito.times(1)).filter(userId, page);
    }

    // Tests for findById
    @Test
    public void testFindByIdExists() {
        int reportId = 1;
        Report report = Mockito.mock(Report.class);

        Mockito.when(reportDao.findById(reportId)).thenReturn(Optional.of(report));

        Optional<Report> result = reportService.findById(reportId);

        Assert.assertTrue(result.isPresent());
        Assert.assertEquals(report, result.get());
        Mockito.verify(reportDao, Mockito.times(1)).findById(reportId);
    }

    @Test
    public void testFindByIdNotExists() {
        int reportId = 999;

        Mockito.when(reportDao.findById(reportId)).thenReturn(Optional.empty());

        Optional<Report> result = reportService.findById(reportId);

        Assert.assertFalse(result.isPresent());
        Mockito.verify(reportDao, Mockito.times(1)).findById(reportId);
    }

    @Test
    public void testFindByIdWithDifferentId() {
        int reportId = 42;
        Report report = Mockito.mock(Report.class);

        Mockito.when(reportDao.findById(reportId)).thenReturn(Optional.of(report));

        Optional<Report> result = reportService.findById(reportId);

        Assert.assertTrue(result.isPresent());
        Assert.assertEquals(report, result.get());
        Mockito.verify(reportDao, Mockito.times(1)).findById(reportId);
    }
}
