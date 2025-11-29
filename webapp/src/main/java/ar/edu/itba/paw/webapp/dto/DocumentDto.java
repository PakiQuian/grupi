package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.db.Document;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.Objects;

public class DocumentDto {

    private int id;
    private String name;
    private String fileType;

    private URI self;

    public static DocumentDto fromDocument(UriInfo uriInfo, Document document) {
        final DocumentDto dto = new DocumentDto();

        dto.id = document.getId();
        dto.name = document.getName();
        dto.fileType = document.getFileType();

        // URIs
        dto.self = uriInfo.getBaseUriBuilder().path("api/documents").path(String.valueOf(document.getId())).build();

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

    public URI getSelf() {
        return self;
    }

    public void setSelf(URI self) {
        this.self = self;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, fileType, self);
    }

}
