package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.form.validations.DocumentIdExists;
import ar.edu.itba.paw.webapp.form.validations.AllowedMimeTypes;

import javax.validation.constraints.NotNull;

public class PaymentReceiptForm {

    @NotNull
    @DocumentIdExists
    @AllowedMimeTypes(allowedTypes = {"application/pdf", "image/jpeg", "image/jpg", "image/png"}, message = "{ValidDocumentMimeType.receipt}")
    private Integer documentId;

    public Integer getDocumentId() {
        return documentId;
    }

    public void setDocumentId(Integer documentId) {
        this.documentId = documentId;
    }

}
