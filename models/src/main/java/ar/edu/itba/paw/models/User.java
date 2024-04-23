package ar.edu.itba.paw.models;

public class User {

    private final long id;
    private final String email, password, firstName, lastName;
    private final Long companyId, locationId;

    public User(
            final long id,
            final String email,
            final String password,
            final String firstName,
            final String lastName,
            final Long companyId,
            final Long locationId
    ) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.companyId = companyId;
        this.locationId = locationId;
    }

    public long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public Long getCompanyId() {
        return companyId;
    }

    public Long getLocationId() {
        return locationId;
    }

}
