package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.NotNull;

public class UploadDocumentForm {

    @NotNull
    private String receipt;

    @NotNull
    private String contentType;

    @NotNull
    private byte[] receiptBytes;

    public String getReceipt() {
        return receipt;
    }

    public void setReceipt(String receipt) {
        this.receipt = receipt;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public byte[] getReceiptBytes() {
        return receiptBytes;
    }

    public void setReceiptBytes(byte[] receiptBytes) {
        this.receiptBytes = receiptBytes;
    }

}
