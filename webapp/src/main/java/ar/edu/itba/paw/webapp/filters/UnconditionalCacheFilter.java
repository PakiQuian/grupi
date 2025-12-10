package ar.edu.itba.paw.webapp.filters;

import org.springframework.stereotype.Component;

import javax.annotation.Priority;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.ext.Provider;
import java.io.IOException;

@Provider
@Component
@Priority(1)
public class UnconditionalCacheFilter implements ContainerResponseFilter {

    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) throws IOException {
        if (!"GET".equalsIgnoreCase(requestContext.getMethod()) || responseContext.getStatus() != 200) {
            return;
        }

        String path = requestContext.getUriInfo().getPath();

        if (path.contains("/assets/")) {
            setUnconditionalPublicCache(responseContext);
            return;
        }

        if (requestContext.getProperty("isPublicDocument") != null) {

            boolean isPublic = (Boolean) requestContext.getProperty("isPublicDocument");

            if (isPublic) {
                setUnconditionalPublicCache(responseContext);
            } else {
                setUnconditionalPrivateCache(responseContext);
            }
        }
    }

    private void setUnconditionalPublicCache(ContainerResponseContext responseContext) {
        responseContext.getHeaders().putSingle(HttpHeaders.CACHE_CONTROL, "public, max-age=31536000, immutable");
        responseContext.getHeaders().remove(HttpHeaders.ETAG);
    }

    private void setUnconditionalPrivateCache(ContainerResponseContext responseContext) {
        responseContext.getHeaders().putSingle(HttpHeaders.CACHE_CONTROL, "private, max-age=31536000, immutable");
        responseContext.getHeaders().remove(HttpHeaders.ETAG);
    }
}