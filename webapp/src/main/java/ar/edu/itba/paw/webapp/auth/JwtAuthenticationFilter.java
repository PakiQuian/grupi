package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.db.User;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailService;
    private final UserService userService;

    @Autowired
    public JwtAuthenticationFilter(
            final JwtService jwtService,
            final AuthenticationManager authenticationManager,
            final UserDetailsService userDetailService,
            final UserService userService
    ) {
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.userDetailService = userDetailService;
        this.userService = userService;
    }

    @Override
    protected void doFilterInternal(
            final HttpServletRequest request,
            final HttpServletResponse response,
            final FilterChain filterChain
    ) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Basic ")) {
            try {
                handleBasicAuth(authHeader, request, response);
            } catch (Exception e) {
                SecurityContextHolder.clearContext();
            }
        }
        filterChain.doFilter(request, response);
    }

    private void handleBasicAuth(final String authHeader, final HttpServletRequest request, final HttpServletResponse response) {
        String base64Credentials = authHeader.substring(6);
        String credentials = new String(Base64.getDecoder().decode(base64Credentials));
        String[] values = credentials.split(":", 2);

        final Optional<User> userOptional = userService.findByEmail(values[0]);
        if (userOptional.isPresent()) {
            final User user = userOptional.get();
            final String[] token = user.getToken().split(":");
            final Instant now = Instant.now();
            final Instant expirationTime = Instant.ofEpochMilli(Long.parseLong(token[1]));

            final AuthUser userDetails = (AuthUser) userDetailService.loadUserByUsername(user.getEmail());

            if (token[0].equals(values[1]) && now.isBefore(expirationTime)) {
                userService.validateAccount(user.getToken());

                final UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } else if (!user.isValidated()) {
                userService.resendValidationEmail(user.getId());
                // TODO: cambiar a bad credentials o algo asi
                throw new BadCredentialsException("User not validated");
            } else {
                final Authentication authentication = authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(values[0], values[1])
                );
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }

            String accessToken = jwtService.generateAccessToken(userDetails);
            String refreshToken = jwtService.generateRefreshToken(userDetails);

            response.addHeader("X-Grupi-Access-Token", accessToken);
            response.addHeader("X-Grupi-Refresh-Token", refreshToken);
        }
    }

}