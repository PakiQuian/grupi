package ar.edu.itba.paw.models.db;

import org.hibernate.annotations.Formula;

import javax.persistence.*;
import java.util.Set;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "users_id_seq")
    @SequenceGenerator(name = "users_id_seq", sequenceName = "users_id_seq", allocationSize = 1)
    private int id;

    @Column(nullable = false, unique = true, length = 30)
    private String email;

    @Column(nullable = false, length = 100)
    private String password;

    @Column(nullable = false, length = 30, name = "first_name")
    private String firstName;

    @Column(nullable = false, length = 30, name = "last_name")
    private String lastName;

    @ManyToOne(optional = false)
    private Location location;

    @Column(unique = true, length = 70)
    private String token;

    @Column(nullable = false)
    private boolean validated;

    @Column(nullable = false)
    private boolean admin;

    @OneToMany(mappedBy = "owner", fetch = FetchType.EAGER)
    private Set<Company> companies;

    @OneToMany(mappedBy = "user", fetch = FetchType.EAGER)
    private Set<Request> requests;

    @Formula("(CONCAT(first_name, ' ', last_name))")
    private String fullName;

    /* default */
    protected User() {
    }

    public User(
            final String email,
            final String password,
            final String firstName,
            final String lastName,
            final Location location,
            final boolean validated,
            final String token,
            final boolean admin
    ) {
        this.email = email;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.location = location;
        this.validated = validated;
        this.token = token;
        this.admin = admin;
    }

    public int getId() {
        return id;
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

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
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

    public Company getCompany() {
        return companies.stream().findFirst().orElse(null);
    }

    public Set<Request> getRequests() {
        return requests;
    }

    public String getFullName() {
        return fullName.trim();
    }

    public String getDisplayName() {
        if (firstName == null) {
            return email;
        }
        return fullName;
    }

}
