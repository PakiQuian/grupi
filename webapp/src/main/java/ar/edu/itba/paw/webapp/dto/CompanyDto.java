package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.db.Company;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.Objects;
import java.util.function.Function;

public class CompanyDto {

    private int id;
    private String name;
    private String address;
    private String email;
    private String phone;
    private boolean validated;
    private String cbu;

    private URI self;
    private URI products;
    private URI owner;
    private URI imageId;

    public static Function<Company, CompanyDto> mapper(UriInfo uriInfo) {
        return c -> fromCompany(uriInfo, c);
    }

    public static CompanyDto fromCompany(UriInfo uriInfo, Company company) {
        final CompanyDto dto = new CompanyDto();

        dto.id = company.getId();
        dto.name = company.getName();
        dto.address = company.getAddress();
        dto.email = company.getEmail();
        dto.phone = company.getPhone();
        dto.validated = company.isValidated();
        dto.cbu = company.getCbu();

        // URIs
        dto.self = uriInfo.getBaseUriBuilder().path("api/companies").path(String.valueOf(company.getId())).build();
        dto.products = uriInfo.getBaseUriBuilder().path("api/products").queryParam("company_id", String.valueOf(company.getId())).build();
        dto.owner = uriInfo.getBaseUriBuilder().path("api/users").path(String.valueOf(company.getOwner().getId())).build();
        dto.imageId = uriInfo.getBaseUriBuilder().path("api/documents").path(String.valueOf(company.getDocumentId())).build();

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

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public boolean isValidated() {
        return validated;
    }

    public void setValidated(boolean validated) {
        this.validated = validated;
    }

    public String getCbu() {
        return cbu;
    }

    public void setCbu(String cbu) {
        this.cbu = cbu;
    }

    public URI getSelf() {
        return self;
    }

    public void setSelf(URI self) {
        this.self = self;
    }

    public URI getProducts() {
        return products;
    }

    public void setProducts(URI products) {
        this.products = products;
    }

    public URI getOwner() {
        return owner;
    }

    public void setOwner(URI owner) {
        this.owner = owner;
    }

    public URI getImageId() {
        return imageId;
    }

    public void setImageId(URI imageId) {
        this.imageId = imageId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, address, email, phone, validated, cbu, self, products, owner, imageId);
    }

}
