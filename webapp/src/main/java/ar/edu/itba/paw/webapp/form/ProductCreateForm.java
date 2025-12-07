package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.form.validations.CategoryIdExists;
import ar.edu.itba.paw.webapp.form.validations.DocumentIdExists;
import ar.edu.itba.paw.webapp.form.validations.AllowedMimeTypes;

import javax.validation.constraints.Digits;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class ProductCreateForm {

    @NotNull
    @Size(min = 1, max = 31)
    private String name;

    @NotNull
    @Size(min = 1, max = 1024)
    private String description;

    @NotNull
    @Min(value = 1)
    @Digits(integer = 8, fraction = 2)
    private Double price;

    @NotNull
    @CategoryIdExists
    private Integer categoryId;

    @NotNull
    @DocumentIdExists
    @AllowedMimeTypes(allowedTypes = {"image/jpeg", "image/jpg", "image/png"}, message = "{ValidDocumentMimeType.image}")
    private Integer imageId;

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

    public Double getPrice() {
        return price;
    }

    public void setPrice(final Double price) {
        this.price = price;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(final Integer categoryId) {
        this.categoryId = categoryId;
    }

    public Integer getImageId() {
        return imageId;
    }

    public void setImageId(final Integer imageId) {
        this.imageId = imageId;
    }

}
