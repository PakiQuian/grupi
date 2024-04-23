package ar.edu.itba.paw.models;

public class User {

    private final int id;
    private final String email, password, firstName, lastName;
    private final Integer companyId, locationId;

    public User(
            final int id,
            final String email,
            final String password,
            final String firstName,
            final String lastName,
            final Integer companyId,
            final Integer locationId
    ) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.companyId = companyId;
        this.locationId = locationId;
    }

    public int getId() {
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

    public Integer getCompanyId() {
        return companyId;
    }

    public Integer getLocationId() {
        return locationId;
    }

}
