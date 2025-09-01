package ar.edu.itba.paw.webapp.mapper;

import ar.edu.itba.paw.interfaces.exception.base.CustomRuntimeException;
import ar.edu.itba.paw.webapp.errors.ProblemDetails;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.Provider;

@Provider
public class ExceptionMapper implements javax.ws.rs.ext.ExceptionMapper<Throwable> {

    @Override
    public Response toResponse(Throwable exception) {
        int status = 500;
        String title = "Internal Server Error";
        String detail = exception.getMessage() != null ? exception.getMessage() : "An unexpected error occurred";
        String type = "about:blank";
        String instance = null;

        if (exception instanceof WebApplicationException) {
            status = ((WebApplicationException) exception).getResponse().getStatus();
            title = exception.getClass().getSimpleName();
        } else if (exception instanceof CustomRuntimeException) {
            status = ((CustomRuntimeException) exception).getStatusCode();
            title = exception.getClass().getSimpleName();
        }

        ProblemDetails details = new ProblemDetails(type, title, status, detail, instance);
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(details)
                .build();
    }

}
