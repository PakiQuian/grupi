package ar.edu.itba.paw.webapp.utils;

import javax.ws.rs.core.*;
import java.util.function.Supplier;

public abstract class ControllerUtils {

    public static <T> Response buildUsingETag(final Request request, final int hashCode, Supplier<T> supplier) {
        final CacheControl cacheControl = new CacheControl();
        cacheControl.setNoCache(true);

        final EntityTag eTag = new EntityTag(String.valueOf(hashCode));
        Response.ResponseBuilder response = request.evaluatePreconditions(eTag);

        if (response == null) {
            response = Response.ok(supplier.get()).tag(eTag);
            cacheControl.setNoStore(false);
        }

        return response.header(HttpHeaders.VARY, "Accept, Content-Type").cacheControl(cacheControl).build();
    }

}
