package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.form.validations.AllowedFiletypes;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.util.logging.Logger;

public class UploadDocumentForm {

    private static final Logger LOGGER = Logger.getLogger(UploadDocumentForm.class.getName());

    @NotNull
    @AllowedFiletypes(filetypes = {"image/jpeg", "image/jpg", "image/png", "application/pdf"})
    private MultipartFile receipt;

    public MultipartFile getReceipt() {
        return receipt;
    }

    public byte[] getReceiptBytes() {
        try {
            return receipt.getBytes();
        } catch (IOException e) {
            LOGGER.severe("Error getting receipt bytes");
            return null;
        }
    }

    public void setReceipt(MultipartFile receipt) {
        this.receipt = receipt;
    }

}
