package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.form.validations.AllowedFiletypes;
import org.springframework.lang.Nullable;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

public class RequestForm {

    @NotNull
    @Min(1)
    private int quantity;

    @NotNull
    @AllowedFiletypes(filetypes = {"image/jpeg", "image/jpg", "image/png", "application/pdf"})
    private MultipartFile document;

    @Nullable
    private String nextURL;

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    @Nullable
    public String getNextURL() {
        return nextURL;
    }

    public void setNextURL(@Nullable String nextURL) {
        this.nextURL = nextURL;
    }

    public void setDocument(MultipartFile document) {
        this.document = document;
    }

    public MultipartFile getDocument() {
        return document;
    }

    public byte[] getDocumentBytes() {
        try {
            return document.getBytes();
        } catch (Exception e) {
            return null;
        }
    }

}
