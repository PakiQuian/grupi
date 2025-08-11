package ar.edu.itba.paw.webapp.auth.filters;

import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.webapp.auth.filters.JwtTokenUtil.JwtTokenDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.core.HttpHeaders;
import java.io.IOException;
import java.util.Optional;

@Component
public class JwtTokenFilter extends OncePerRequestFilter {

    private static final String AUTH_HEADER_TYPE = "Bearer";

    private final UserDetailsService userDetailsService;
    private final UserService userService;
    private final JwtTokenUtil jwtTokenUtil;

    @Autowired
    public JwtTokenFilter(final UserDetailsService userDetailsService,
                          final UserService userService,
                          final JwtTokenUtil jwtTokenUtil) {
        this.userDetailsService = userDetailsService;
        this.userService = userService;
        this.jwtTokenUtil = jwtTokenUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        final String header = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (!StringUtils.hasText(header) || !header.startsWith(AUTH_HEADER_TYPE)) {
            chain.doFilter(request, response);
            return;
        }

        final String token = header.substring(AUTH_HEADER_TYPE.length()).trim();

        JwtTokenDetails jwtDetails = jwtTokenUtil.validate(token);
        if (jwtDetails == null) {
            response.addHeader("WWW-Authenticate", "Bearer realm=\"Grupi\"");
            chain.doFilter(request, response);
            return;
        }

        final UserDetails userDetails = userDetailsService.loadUserByUsername(jwtDetails.getEmail());
        if (userDetails == null) {
            response.addHeader("WWW-Authenticate", "Bearer realm=\"Grupi\"");
            chain.doFilter(request, response);
            return;
        }

        // Si es un refresh token, generamos nuevos tokens
        if (jwtDetails.isRefreshToken()) {
            final Optional<User> maybeUser = userService.findByEmail(userDetails.getUsername());
            if (maybeUser.isPresent()) {
                final User user = maybeUser.get();
                final ServletUriComponentsBuilder uriBuilder = ServletUriComponentsBuilder.fromContextPath(request);
                response.setHeader("X-Grupi-AuthToken", jwtTokenUtil.generateAccessToken(uriBuilder, user));
                response.setHeader("X-Grupi-RefreshToken", jwtTokenUtil.generateRefreshToken(uriBuilder, user));
            }
        }

        // Creamos la autenticación en el contexto
        final UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        chain.doFilter(request, response);
    }
}
