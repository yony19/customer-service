package com.qespe.customer_service.shared.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtProvider {

    private final JwtProperties props;
    private SecretKey key;

    @Value("${security.jwt.audience:pos-api}")
    private String expectedAudience;

    @Value("${security.jwt.enforce-audience:false}")
    private boolean enforceAudience;

    public JwtProvider(JwtProperties props) {
        this.props = props;
    }

    @PostConstruct
    public void init() {
        this.key = Keys.hmacShaKeyFor(props.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    public UUID extractUserId(String token) {
        return UUID.fromString(parseClaims(token).getSubject());
    }

    public UUID extractCompanyId(String token) {
        Claims claims = parseClaims(token);
        String value = (String) claims.get("companyId");
        return value != null ? UUID.fromString(value) : null;
    }

    public boolean extractSuperadmin(String token) {
        Boolean value = parseClaims(token).get("superadmin", Boolean.class);
        return value != null && value;
    }

    public String resolveToken(HttpServletRequest request) {
        String bearer = request.getHeader("Authorization");
        if (bearer != null && bearer.startsWith("Bearer ")) {
            return bearer.substring(7);
        }
        return null;
    }

    private Claims parseClaims(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        if (enforceAudience) {
            java.util.Set<String> aud = claims.getAudience();
            if (aud == null || !aud.contains(expectedAudience)) {
                throw new JwtException("Invalid token audience");
            }
        }
        return claims;
    }
}
