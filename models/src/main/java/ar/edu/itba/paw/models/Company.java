package ar.edu.itba.paw.models;

public class Company {

    private final long id;
    private final String name, address, email, phone;

    public Company(final long id, final String name, final String address, final String email, final String phone) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.email = email;
        this.phone = phone;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

}