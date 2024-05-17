package ar.edu.itba.paw.models.db;

public class Product {

    private final int id, companyId, imageId, categoryId;
    private final String name, description;
    private final double price;

    private Company company;
    private Category category;

    public Product(final int id, final String name, final String description, final double price, final int companyId, final int imageId, final int categoryId) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.companyId = companyId;
        this.imageId = imageId;
        this.categoryId = categoryId;
    }

    public Product(final int id, final String name, final String description, final double price, final Company company, final int imageId, final Category category) {
        this(id, name, description, price, company.getId(), imageId, category.getId());
        this.company = company;
        this.category = category;
    }

    public int getId() {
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

    public int getCompanyId() {
        return companyId;
    }

    public Company getCompany() {
        return company;
    }

    public int getImageId() {
        return imageId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public Category getCategory() {
        return category;
    }

}
