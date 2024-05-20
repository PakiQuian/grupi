package ar.edu.itba.paw.models.db;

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

    @OneToMany(mappedBy = "owner", fetch = FetchType.EAGER)
    private Set<Company> companies;

    @OneToMany(mappedBy = "user", fetch = FetchType.EAGER)
    private Set<Request> requests;

    /* default */ protected User() {
    }

    public User(
            final String email,
            final String password,
            final String firstName,
            final String lastName,
            final Location location
    ) {
        this.email = email;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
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

    public Location getLocation() {
        return location;
    }

    public Company getCompany() {
        return companies.stream().findFirst().orElse(null);
    }

    public Set<Request> getRequests() {
        return requests;
    }

}
