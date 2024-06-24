package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.form.validations.AllowedFiletypes;
import ar.edu.itba.paw.webapp.form.validations.AllowedSize;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;
import java.io.IOException;

public class UploadDocumentForm {

    private static final Logger LOGGER = LoggerFactory.getLogger(UploadDocumentForm.class);

    @NotNull
    @AllowedSize
    @AllowedFiletypes(filetypes = {"image/jpeg", "image/jpg", "image/png", "application/pdf"})
    private MultipartFile receipt;

    public MultipartFile getReceipt() {
        return receipt;
    }

    public byte[] getReceiptBytes() {
        try {
            return receipt.getBytes();
        } catch (IOException e) {
            LOGGER.error("Error getting receipt bytes");
            return null;
        }
    }

    public void setReceipt(MultipartFile receipt) {
        this.receipt = receipt;
    }

}
