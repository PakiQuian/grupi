package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.db.User;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.Date;
import java.util.Objects;
import java.util.function.Function;

public class UserDto {

    private int id;
    private String email;
    private String password;
    private String firstName;
    private String lastName;
    private boolean validated;
    private boolean admin;
    private int blockLevel;
    private Date blockedUntil;
    private boolean isBlocked;
    private boolean hasReports;
    private boolean isCompany;
    private String preferredLanguage;

    private URI self;
    private URI location;
    private URI company;
    private URI requests;
    private URI reports;

    public static Function<User, UserDto> mapper(UriInfo uriInfo) {
        return u -> fromUser(uriInfo, u);
    }

    public static UserDto fromUser(UriInfo uriInfo, User user) {
        final UserDto dto = new UserDto();

        dto.id = user.getId();
        dto.email = user.getEmail();
        dto.firstName = user.getFirstName();
        dto.lastName = user.getLastName();
        dto.admin = user.isAdmin();
        dto.validated = user.isValidated();
        dto.blockLevel = user.getBlockLevel();
        dto.blockedUntil = user.getBlockedUntil();
        dto.isBlocked = user.getIsBlocked();
        dto.hasReports = user.hasReports();
        dto.isCompany = user.getIsCompany();
        dto.preferredLanguage = user.getPreferredLanguage();

        // URIs
        dto.self = uriInfo.getBaseUriBuilder().path("api/users").path(String.valueOf(user.getId())).build();
        dto.location = uriInfo.getBaseUriBuilder().path("api/locations").path(String.valueOf(user.getLocation().getId())).build();
        if (user.getCompany() != null) {
            dto.company = uriInfo.getBaseUriBuilder().path("api/companies").path(String.valueOf(user.getCompany().getId())).build();
        } else {
            dto.company = null;
        }
        dto.requests = uriInfo.getBaseUriBuilder().path("api/requests").queryParam("user_id", String.valueOf(user.getId())).build();
        dto.reports = uriInfo.getBaseUriBuilder().path("api/users").path(String.valueOf(user.getId())).path("reports").build();

        return dto;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public boolean isAdmin() {
        return admin;
    }

    public void setAdmin(boolean admin) {
        this.admin = admin;
    }

    public boolean isValidated() {
        return validated;
    }

    public void setValidated(boolean validated) {
        this.validated = validated;
    }

    public int getBlockLevel() {
        return blockLevel;
    }

    public void setBlockLevel(int blockLevel) {
        this.blockLevel = blockLevel;
    }

    public Date getBlockedUntil() {
        return blockedUntil;
    }

    public void setBlockedUntil(Date blockedUntil) {
        this.blockedUntil = blockedUntil;
    }

    public boolean isHasReports() {
        return hasReports;
    }

    public void setHasReports(boolean hasReports) {
        this.hasReports = hasReports;
    }

    public boolean getIsCompany() {
        return isCompany;
    }

    public void setIsCompany(boolean isCompany) {
        this.isCompany = isCompany;
    }

    public String getPreferredLanguage() {
        return preferredLanguage;
    }

    public void setPreferredLanguage(final String preferredLanguage) {
        this.preferredLanguage = preferredLanguage;
    }

    public URI getSelf() {
        return self;
    }

    public void setSelf(URI self) {
        this.self = self;
    }

    public URI getLocation() {
        return location;
    }

    public void setLocation(URI location) {
        this.location = location;
    }

    public URI getCompany() {
        return company;
    }

    public void setCompany(URI company) {
        this.company = company;
    }

    public URI getRequests() {
        return requests;
    }

    public void setRequests(URI requests) {
        this.requests = requests;
    }

    public URI getReports() {
        return reports;
    }

    public void setReports(URI reports) {
        this.reports = reports;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, email, password, firstName, lastName, validated, admin, blockLevel, blockedUntil, isBlocked, hasReports, isCompany, preferredLanguage, self, location, company, requests, reports);
    }

}
