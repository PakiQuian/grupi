package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.ReportDao;
import ar.edu.itba.paw.interfaces.exception.UserNotFoundException;
import ar.edu.itba.paw.interfaces.service.ReportService;
import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.Report;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Optional;

@Service
public class ReportServiceImpl implements ReportService {

    private final ReportDao reportDao;

    private final UserService userService;

    @Autowired
    public ReportServiceImpl(final ReportDao reportDao, final UserService userService) {
        this.reportDao = reportDao;
        this.userService = userService;
    }

    @Transactional
    @Override
    public Report create(final String description, final Company company, final int userId) {
        final User user = userService.findById(userId).orElseThrow(UserNotFoundException::new);
        return reportDao.create(description, new Date(), true, company, user);
    }

    @Transactional(readOnly = true)
    @Override
    public Paginator<Report> filter(final QueryArguments conditions, final int page, final String orderBy, final boolean desc) {
        return reportDao.filter(conditions, Math.max(page, 0), orderBy, desc);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Report> findById(final int id) {
        return reportDao.findById(id);
    }

}
