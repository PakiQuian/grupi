package ar.edu.itba.paw.models;

public class Product {

    private final long id, companyId;
    private final String name, description;
    private final double price;

    public Product(final long id, final String name, final String description, final double price,
            final long companyId) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.companyId = companyId;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public double getPrice() {
        return price;
    }

    public long getCompanyId() {
        return companyId;
    }
}
