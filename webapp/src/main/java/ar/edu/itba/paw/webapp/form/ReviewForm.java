package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.form.validations.ProductIdExists;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class ReviewForm {

    @NotNull
    @Min(value = 1)
    @Max(value = 5)
    private Double rating;

    @NotNull
    @Size(min = 1, max = 1024)
    private String description;

    public double getRating() {
        return rating;
    }

    public void setRating(final double rating) {
        this.rating = rating;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(final String description) {
        this.description = description;
    }

}