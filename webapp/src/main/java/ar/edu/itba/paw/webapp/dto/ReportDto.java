package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.db.Report;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.Date;
import java.util.Objects;
import java.util.function.Function;

public class ReportDto {

    private int id;
    private String description;
    private Date createdAt;
    private boolean userReported;

    private URI self;
    private URI user;
    private URI company;

    public static Function<Report, ReportDto> mapper(UriInfo uriInfo, int userId) {
        return r -> fromReport(uriInfo, userId, r);
    }

    public static ReportDto fromReport(UriInfo uriInfo, int userId, Report report) {
        final ReportDto dto = new ReportDto();

        dto.id = report.getId();
        dto.description = report.getDescription();
        dto.createdAt = report.getCreatedAt();
        dto.userReported = report.isUserReported();

        // URIs
        dto.self = uriInfo.getBaseUriBuilder().path("api/users").path(String.valueOf(userId)).path("reports").path(String.valueOf(report.getId())).build();
        dto.user = uriInfo.getBaseUriBuilder().path("api/users").path(String.valueOf(report.getUser().getId())).build();
        dto.company = uriInfo.getBaseUriBuilder().path("api/companies").path(String.valueOf(report.getCompany().getId())).build();

        return dto;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isUserReported() {
        return userReported;
    }

    public void setUserReported(boolean userReported) {
        this.userReported = userReported;
    }

    public URI getSelf() {
        return self;
    }

    public void setSelf(URI self) {
        this.self = self;
    }

    public URI getUser() {
        return user;
    }

    public void setUser(URI user) {
        this.user = user;
    }

    public URI getCompany() {
        return company;
    }

    public void setCompany(URI company) {
        this.company = company;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, description, createdAt, userReported, self, user, company);
    }

}

