package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.Document;
import ar.edu.itba.paw.models.db.Product;
import ar.edu.itba.paw.models.db.Request;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.Objects;

public class DocumentDto {

    private int id;
    private String name;
    private String fileType;

    private URI selfUri;
    private URI companyUri;
    private URI productUri;
    private URI requestUri;

    public static DocumentDto fromDocument(UriInfo uriInfo, Document document) {
        final DocumentDto dto = new DocumentDto();

        dto.id = document.getId();
        dto.name = document.getName();
        dto.fileType = document.getFileType();

        dto.selfUri = uriInfo.getBaseUriBuilder().path("api/documents").path(String.valueOf(document.getId())).build();

        Company company = document.getCompany();
        if (company != null)
            dto.companyUri = uriInfo.getBaseUriBuilder().path("api/companies").path(String.valueOf(company.getId())).build();

        Product product = document.getProduct();
        if (product != null)
            dto.productUri = uriInfo.getBaseUriBuilder().path("api/products").path(String.valueOf(product.getId())).build();

        Request request = document.getDownPaymentRequest();
        if (request == null)
            request = document.getFinalPaymentRequest();
        if (request != null)
            dto.requestUri = uriInfo.getBaseUriBuilder().path("api/requests").path(String.valueOf(request.getId())).build();

        return dto;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    public URI getSelfUri() {
        return selfUri;
    }

    public void setSelfUri(URI selfUri) {
        this.selfUri = selfUri;
    }

    public URI getCompanyUri() {
        return companyUri;
    }

    public void setCompanyUri(URI companyUri) {
        this.companyUri = companyUri;
    }

    public URI getProductUri() {
        return productUri;
    }

    public void setProductUri(URI productUri) {
        this.productUri = productUri;
    }

    public URI getRequestUri() {
        return requestUri;
    }

    public void setRequestUri(URI requestUri) {
        this.requestUri = requestUri;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, fileType, selfUri, companyUri, productUri, requestUri);
    }

}
