package ar.edu.itba.paw.webapp.auth;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class JwtService {
    private final long ACCESS_TOKEN_EXPIRATION = 1 * 60 * 60 * 1000; // 1 hora
    private final long REFRESH_TOKEN_EXPIRATION = 7 * 24 * 60 * 60 * 1000; // 7 días

    private final SecretKey accessKey = Keys.hmacShaKeyFor("5XyX0soPFIM2RQd25A8lUpEaulN0j6_Tq9L_3owbX_x5TlunmS_PQ3VGc-p4WYP-DR9dqZymp3UrQ3zuxTq1Ea".getBytes());
    private final SecretKey refreshKey = Keys.hmacShaKeyFor("c8hMEdnTXLhGQza9pqZDiVDJIR-iDUzkQWX8Y8XysMx5wLk2V7asCeiGV6WzbhxTVJDR24ZANhvbmy-rQH4MKq".getBytes());


    private Claims verifyToken(String token, SecretKey key) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public Claims verifyAccessToken(String token) {
        return verifyToken(token, accessKey);
    }

    public Claims verifyRefreshToken(String token) {
        return verifyToken(token, refreshKey);
    }

    public String generateAccessToken(AuthUser userDetails) {
        return generateToken(userDetails, new Date(), ACCESS_TOKEN_EXPIRATION, accessKey);
    }

    public String generateRefreshToken(AuthUser userDetails) {
        return generateToken(userDetails, new Date(), REFRESH_TOKEN_EXPIRATION, refreshKey);
    }

    public String regenerateRefreshToken(AuthUser userDetails, Claims claims) {
        Date issuedAt = claims.getIssuedAt();
        
        return generateToken(userDetails, issuedAt, REFRESH_TOKEN_EXPIRATION, refreshKey);
    }

    private String generateToken(AuthUser userDetails, Date issuedAt, long expiration, SecretKey key) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList()));
        claims.put("userId", userDetails.getUserId());

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(userDetails.getUsername())
                .setIssuedAt(issuedAt)
                .setExpiration(new Date(issuedAt.getTime() + expiration))
                .signWith(key, SignatureAlgorithm.HS512)
                .compact();
    }
}