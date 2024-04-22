package ar.edu.itba.paw.webapp.form;

import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.Min;
import javax.validation.constraints.Size;
public class ProductForm {

    //TODO: Add validations

    @Min(value = 0, message = "Company ID must exist")
    private int companyId;

    @Size(min = 1, max = 30)
    private String name;

    @Size(min = 1, max = 100)
    private String description;

    private double price;

    @Min(value = 0, message = "Category ID must exist")
    private int categoryId;

    private MultipartFile image;

    public int getCompanyId() {
        return companyId;
    }

    public void setCompanyId(final int companyId) {
        this.companyId = companyId;
    }

    public String getName() {
        return name;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(final String description) {
        this.description = description;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(final double price) {
        this.price = price;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(final int categoryId) {
        this.categoryId = categoryId;
    }

    public MultipartFile getImage() {
        return image;
    }

    public void setImage(final MultipartFile image) {
        this.image = image;
    }
}
