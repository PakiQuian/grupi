package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.form.validations.AllowedFiletypes;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;
import java.io.IOException;

public class UploadDocumentForm {

    @NotNull
    @AllowedFiletypes(filetypes = {"image/jpeg", "image/jpg", "image/png", "application/pdf"})
    private MultipartFile document;

    public void setDocument(MultipartFile document) {
        this.document = document;
    }

    public MultipartFile getDocument() {
        return document;
    }

    public byte[] getDocumentBytes() {
        try {
            return document.getBytes();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
