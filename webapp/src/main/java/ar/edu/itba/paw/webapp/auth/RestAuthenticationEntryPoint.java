package ar.edu.itba.paw.webapp.auth;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final String ERROR_MESSAGE = "Authentication is needed";

    private final String corsBasePath;

    public RestAuthenticationEntryPoint(final String corsBasePath) {
        this.corsBasePath = corsBasePath;
    }

    @Override
    public void commence(
            final HttpServletRequest request,
            final HttpServletResponse response,
            final AuthenticationException authenticationException
    ) throws IOException {
        response.setHeader("Access-Control-Allow-Origin", corsBasePath);
        response.setHeader("Access-Control-Allow-Credentials", "true");
        response.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS, DELETE, HEAD");
        response.setHeader("Access-Control-Max-Age", "3600");
        response.setHeader("Access-Control-Allow-Headers", "Authorization, Content-Type, Accept, Origin");
        response.setHeader("Access-Control-Expose-Headers", "Authorization, X-Grupi-Access-Token, X-Grupi-Refresh-Token");

        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.getOutputStream().println("{ \"message\": \"" + ERROR_MESSAGE + "\" }");
    }

}
