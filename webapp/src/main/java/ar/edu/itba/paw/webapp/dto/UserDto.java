package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.db.User;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.function.Function;

public class UserDto {

    private String email;
    private String password; // write only
    private String firstName;
    private String lastName;
    private int locationId;
    private boolean validated;
    private boolean admin;
    private URI self;
    private URI companies;
    private URI requests;
    private URI reports;

    public static Function<User, UserDto> mapper(UriInfo uriInfo) {
        return u -> fromUser(uriInfo, u);
    }

    public static UserDto fromUser(UriInfo uriInfo, User user) {
        final UserDto dto = new UserDto();

        dto.email = user.getEmail();
        dto.firstName = user.getFirstName();
        dto.lastName = user.getLastName();
        dto.admin = user.isAdmin();
        dto.validated = user.isValidated();

        // URIs
        dto.self = uriInfo.getBaseUriBuilder().path("api/users").path(String.valueOf(user.getId())).build();
        dto.companies = uriInfo.getBaseUriBuilder().path("api/companies").queryParam("owner_id", String.valueOf(user.getId())).build();
        dto.requests = uriInfo.getBaseUriBuilder().path("api/requests").queryParam("user_id", String.valueOf(user.getId())).build();
        dto.reports = uriInfo.getBaseUriBuilder().path("api/reports").queryParam("user_id", String.valueOf(user.getId())).build();

        return dto;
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

    public int getLocationId() {
        return locationId;
    }

    public void setLocationId(int locationId) {
        this.locationId = locationId;
    }

    public boolean isValidated() {
        return validated;
    }

    public void setValidated(boolean validated) {
        this.validated = validated;
    }

    public boolean isAdmin() {
        return admin;
    }

    public void setAdmin(boolean admin) {
        this.admin = admin;
    }

    public URI getSelf() {
        return self;
    }

    public void setSelf(URI self) {
        this.self = self;
    }

    public URI getCompanies() {
        return companies;
    }

    public void setCompanies(URI companies) {
        this.companies = companies;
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

}
