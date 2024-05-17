package ar.edu.itba.paw.models.db;

public class User {

    private final int id;
    private final String email, password, firstName, lastName;
    private final Integer companyId, locationId;

    private Company company;
    private Location location;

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

    public User(
            final int id,
            final String email,
            final String password,
            final String firstName,
            final String lastName,
            final Company company,
            final Location location
    ) {
        this(id, email, password, firstName, lastName, company == null ? null : company.getId(), location.getId());
        this.company = company;
        this.location = location;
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

    public Company getCompany() {
        return company;
    }

    public Location getLocation() {
        return location;
    }

}
