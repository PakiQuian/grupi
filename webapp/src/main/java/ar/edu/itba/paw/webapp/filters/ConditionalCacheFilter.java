package ar.edu.itba.paw.webapp.filters;

import org.springframework.stereotype.Component;

import javax.annotation.Priority;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import javax.ws.rs.core.EntityTag;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.Provider;
import java.io.IOException;

@Provider
@Component
@Priority(2)
public class ConditionalCacheFilter implements ContainerResponseFilter {

    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) throws IOException {
        if (!"GET".equalsIgnoreCase(requestContext.getMethod()) || responseContext.getStatus() != 200 || responseContext.getEntity() == null) {
            return;
        }

        if (requestContext.getUriInfo().getPath().contains("/assets/") || requestContext.getProperty("isPublicDocument") != null) {
            return;
        }

        Object entity = responseContext.getEntity();
        int hash = entity.hashCode();
        EntityTag etag = new EntityTag(String.valueOf(hash));

        Response.ResponseBuilder builder = requestContext.getRequest().evaluatePreconditions(etag);

        if (builder != null) {
            responseContext.setStatus(Response.Status.NOT_MODIFIED.getStatusCode());
            responseContext.setEntity(null);
            responseContext.getHeaders().remove(HttpHeaders.CONTENT_TYPE);
            responseContext.getHeaders().remove(HttpHeaders.CONTENT_LENGTH);
            responseContext.getHeaders().putSingle(HttpHeaders.ETAG, etag);
            responseContext.getHeaders().putSingle(HttpHeaders.CACHE_CONTROL, "no-transform, must-revalidate, max-age=0");
            return;
        }

        responseContext.getHeaders().add(HttpHeaders.ETAG, etag);
        responseContext.getHeaders().add(HttpHeaders.CACHE_CONTROL, "no-transform, must-revalidate, max-age=0");
    }

}
