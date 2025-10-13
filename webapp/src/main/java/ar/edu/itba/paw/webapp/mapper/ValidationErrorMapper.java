package ar.edu.itba.paw.webapp.mapper;

import ar.edu.itba.paw.webapp.errors.ProblemDetails;

import javax.validation.ValidationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.Provider;

@Provider
public class ValidationErrorMapper implements javax.ws.rs.ext.ExceptionMapper<ValidationException> {

    @Override
    public Response toResponse(ValidationException exception) {
        String detail = exception.getMessage() != null ? exception.getMessage() : "Validation failed";
        
        ProblemDetails problemDetails = new ProblemDetails(
            "about:blank",
            "Validation Error",
            400,
            detail,
            null
        );
        
        return Response.status(400)
                .type(MediaType.APPLICATION_JSON)
                .entity(problemDetails)
                .build();
    }
}
