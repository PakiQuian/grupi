package ar.edu.itba.paw.interfaces.service;

import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.Report;
import ar.edu.itba.paw.models.db.User;

import java.util.Date;

public interface ReportService {

    Report create(final String description, final Company company, final int userId);

}
