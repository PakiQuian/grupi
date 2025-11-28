package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.exception.DocumentNotFoundException;
import ar.edu.itba.paw.interfaces.service.DocumentService;
import ar.edu.itba.paw.models.db.Document;
import ar.edu.itba.paw.webapp.CustomMediaType;
import ar.edu.itba.paw.webapp.dto.DocumentDto;
import ar.edu.itba.paw.webapp.form.DocumentForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.*;

@Path("/api/documents")
@Component
public class DocumentController {

    @Context
    private UriInfo uriInfo;

    private final DocumentService documentService;

    @Autowired
    public DocumentController(final DocumentService documentService) {
        this.documentService = documentService;
    }

    @GET
    @Path("/{document_id:\\d+}")
    @Produces({"image/png", "image/png", "image/jpeg", "application/pdf"})
    public Response getDocument(@PathParam("document_id") final int documentId) {
        final Document document = documentService.findById(documentId).orElseThrow(DocumentNotFoundException::new);
        final Response.ResponseBuilder builder = Response.ok(document.getBytes())
                .header(HttpHeaders.CONTENT_DISPOSITION, String.format("inline; filename=\"%s\"", document.getName()))
                .header(HttpHeaders.CONTENT_TYPE, document.getFileType());
        // TODO: eTag + MaxAge
        return builder.build();
    }

    @POST
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(CustomMediaType.APPLICATION_DOCUMENT_JSON)
    public Response uploadDocument(@Valid @BeanParam final DocumentForm form) {
        final String fileName = form.getFormDataBodyPart().getContentDisposition().getFileName();
        final String fileType = form.getFormDataBodyPart().getMediaType().toString();
        final Document document = documentService.create(fileName, fileType, form.getBytes());
        final DocumentDto dto = DocumentDto.fromDocument(uriInfo, document);
        return Response.created(uriInfo.getBaseUriBuilder().path("api/documents").path(String.valueOf(document.getId())).build()).entity(dto).build();
    }

}
