package ar.edu.itba.paw.webapp.auth.filters;

import ar.edu.itba.paw.webapp.auth.AuthUser;
import ar.edu.itba.paw.webapp.auth.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
@Order(2)
public class BearerAuthorizationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailService;

    @Autowired
    public BearerAuthorizationFilter(final JwtService jwtService, final UserDetailsService userDetailService) {
        this.jwtService = jwtService;
        this.userDetailService = userDetailService;
    }

    @Override
    protected void doFilterInternal(
            final HttpServletRequest request,
            final HttpServletResponse response,
            final FilterChain filterChain
    ) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            try {
                String token = authHeader.substring(7);
                validateAndSetAuthentication(token, response);
            } catch (Exception e) {
                SecurityContextHolder.clearContext();
            }
        }
        filterChain.doFilter(request, response);
    }

    private void validateAndSetAuthentication(final String token, final HttpServletResponse response) {
        Claims accessClaims;
        try {
            accessClaims = jwtService.verifyAccessToken(token);
        } catch (Exception e1) {
            try {
                Claims refreshClaims = jwtService.verifyRefreshToken(token);
                AuthUser userDetails = (AuthUser) userDetailService.loadUserByUsername(refreshClaims.getSubject());

                String newAccessToken = jwtService.generateAccessToken(userDetails);
                String newRefreshToken = jwtService.generateRefreshToken(userDetails);

                SecurityContextHolder.getContext().setAuthentication(
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities())
                );

                response.setHeader("X-Grupi-Access-Token", newAccessToken);
                response.setHeader("X-Grupi-Refresh-Token", newRefreshToken);
                response.setHeader("X-Grupi-User-Id", String.valueOf(userDetails.getUserId()));
                return;
            } catch (Exception e2) {
                throw new JwtException("Invalid token");
            }
        }

        AuthUser userDetails = (AuthUser) userDetailService.loadUserByUsername(accessClaims.getSubject());
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities())
        );

        String refreshToken = jwtService.regenerateRefreshToken(userDetails, accessClaims);
        response.setHeader("X-Grupi-Refresh-Token", refreshToken);
    }

}