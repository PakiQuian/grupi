package ar.edu.itba.paw.interfaces.service;

import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.Report;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;

import java.util.Optional;

public interface ReportService {

    Report create(final String description, final Company company, final int userId);

    Paginator<Report> filter(final QueryArguments conditions, final int page, final String orderBy, final boolean desc);

    Optional<Report> findById(final int id);

}
