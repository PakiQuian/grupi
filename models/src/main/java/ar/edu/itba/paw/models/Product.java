package ar.edu.itba.paw.models;

public class Product {

    private final long id, companyId, imageId, categoryId;
    private final String name, description;
    private final double price;

    private Company company;

    public Product(final long id, final String name, final String description, final double price, final long companyId, final long imageId, final long categoryId) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.companyId = companyId;
        this.imageId = imageId;
        this.categoryId = categoryId;
    }

    public Product(final long id, final String name, final String description, final double price, final Company company, final long imageId, final long categoryId) {
        this(id, name, description, price, company.getId(), imageId,categoryId);
        this.company = company;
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

    public Company getCompany() {
        return company;
    }

    public long getImageId() {
        return imageId;
    }

    public long getCategoryId(){
        return categoryId;
    }

}
