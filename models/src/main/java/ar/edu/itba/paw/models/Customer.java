package ar.edu.itba.paw.models;

public class Customer {

    private final long id;
    private final String email, address;

    public Customer(final long id, final String email, final String address) {
        this.id = id;
        this.email = email;
        this.address = address;
    }

    public long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getAddress() {
        return address;
    }
}
