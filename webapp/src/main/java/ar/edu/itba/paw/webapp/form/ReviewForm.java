package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.form.validations.CompanyIdExists;
import ar.edu.itba.paw.webapp.form.validations.IsUserOwnerOfProduct;
import ar.edu.itba.paw.webapp.form.validations.LocationIdExists;
import ar.edu.itba.paw.webapp.form.validations.ProductIdExists;
import org.springframework.lang.Nullable;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.Size;

public class ReviewForm {

    private int productId;

    private int companyId;

    @Min(value = 1)
    @Max(value = 5)
    private double rating;

    @Size(min = 1, max = 100)
    private String description;

    public int getProductId() {
        return productId;
    }

    public void setProductId(final int productId) {
        this.productId = productId;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(final double rating) {
        this.rating = rating;
    }

    public int getCompanyId() {
        return companyId;
    }

    public void setCompanyId(final int companyId) {
        this.companyId = companyId;
    }

    public String getDescription() {
        return description;
    }
    public void setDescription(final String description) {
        this.description = description;
    }

}