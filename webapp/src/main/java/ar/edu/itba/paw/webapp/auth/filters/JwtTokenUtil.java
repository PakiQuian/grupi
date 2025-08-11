package ar.edu.itba.paw.webapp.auth.filters;

import ar.edu.itba.paw.models.db.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

@Component
public class JwtTokenUtil {

    private static final long ACCESS_EXPIRATION_TIME_MILLIS = 10 * 60 * 1000; // 10 minutos
    private static final long REFRESH_EXPIRATION_TIME_MILLIS = 7 * 24 * 60 * 60 * 1000; // 1 semana

    private static final String TOKEN_TYPE_CLAIM = "tokenType";
    private static final String TOKEN_TYPE_ACCESS = "access";
    private static final String TOKEN_TYPE_REFRESH = "refresh";

    private final Key secretKey;

    public JwtTokenUtil(@Value("classpath:openssl/secret.key") Resource jwtKeyResource) throws IOException {
        byte[] keyBytes = jwtKeyResource.getInputStream().readAllBytes();
        this.secretKey = Keys.hmacShaKeyFor(new String(keyBytes, StandardCharsets.UTF_8).getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(ServletUriComponentsBuilder uriBuilder, User user) {
        return Jwts.builder()
                .setSubject(user.getEmail())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + ACCESS_EXPIRATION_TIME_MILLIS))
                .claim("name", user.getEmail())
                .claim("selfUrl", uriBuilder.path("/api/users/" + user.getId()).toUriString())
                .claim(TOKEN_TYPE_CLAIM, TOKEN_TYPE_ACCESS)
                .signWith(secretKey)
                .compact();
    }

    public String generateRefreshToken(ServletUriComponentsBuilder uriBuilder, User user) {
        return Jwts.builder()
                .setSubject(user.getEmail())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + REFRESH_EXPIRATION_TIME_MILLIS))
                .claim("name", user.getEmail())
                .claim("selfUrl", uriBuilder.path("/api/users/" + user.getId()).toUriString())
                .claim(TOKEN_TYPE_CLAIM, TOKEN_TYPE_REFRESH)
                .signWith(secretKey)
                .compact();
    }

    public JwtTokenDetails validate(String token) {
        try {
            Claims claims = Jwts.parser()
                    .setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            if (claims.getExpiration().before(new Date())) {
                return null; // token vencido
            }

            String tokenType = claims.get(TOKEN_TYPE_CLAIM, String.class);
            return new JwtTokenDetails(
                    claims.getSubject(),
                    TOKEN_TYPE_REFRESH.equals(tokenType)
            );
        } catch (JwtException e) {
            return null; // firma inválida o token corrupto
        }
    }

    public static class JwtTokenDetails {

        private final String email;
        private final boolean refreshToken;

        public JwtTokenDetails(String email, boolean refreshToken) {
            this.email = email;
            this.refreshToken = refreshToken;
        }

        public String getEmail() {
            return email;
        }

        public boolean isRefreshToken() {
            return refreshToken;
        }

    }

}
