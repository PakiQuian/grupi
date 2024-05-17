package ar.edu.itba.paw.models.db;

public class Company {

    private final int id;
    private final String name, address, email, phone;
    private final boolean active;
    private final Integer imageId;

    public Company(final int id, final String name, final String address, final String email, final String phone, final boolean active, final Integer imageId) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.email = email;
        this.phone = phone;
        this.active = active;
        this.imageId= imageId;
    }

    public int getId() {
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

    public Integer getImageId() { return imageId;}

    public boolean isActive() {
        return active;
    }

    @Override
    public boolean equals(Object o) {
        return (this == o) || (o instanceof Company c && id == c.id);
    }

}