package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.form.validations.AllowedFiletypes;
import ar.edu.itba.paw.webapp.form.validations.AllowedSize;
import ar.edu.itba.paw.webapp.form.validations.CategoryIdExists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.Nullable;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.Digits;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.IOException;

public class EditProductForm {

    private static final Logger LOGGER = LoggerFactory.getLogger(EditProductForm.class);

    @Size(min = 1, max = 30)
    private String name;

    @Size(min = 1, max = 100)
    private String description;

    @Min(value = 0)
    @Digits(integer = 8, fraction = 2)
    private double price;

    @CategoryIdExists
    private int categoryId;

    @NotNull
    @AllowedSize
    @AllowedFiletypes(optional = true)
    private MultipartFile document;

    @Nullable
    private String nextURL;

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

    public MultipartFile getDocument() {
        return document;
    }

    public byte[] getDocumentBytes() {
        try {
            return document.getBytes();
        } catch (IOException e) {
            LOGGER.error("Error getting product image bytes");
            return null;
        }
    }

    public void setDocument(final MultipartFile document) {
        this.document = document;
    }

    @Nullable
    public String getNextURL() {
        return nextURL;
    }

    public void setNextURL(final String nextURL) {
        this.nextURL = nextURL;
    }

}
