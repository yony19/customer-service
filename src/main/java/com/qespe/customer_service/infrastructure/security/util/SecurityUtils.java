package com.qespe.customer_service.infrastructure.security.util;

import com.qespe.customer_service.shared.exception.AccessDeniedException;
import com.qespe.customer_service.shared.security.JwtProvider;
import jakarta.servlet.http.HttpServletRequest;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
public class SecurityUtils {

    private final JwtProvider jwtProvider;

    public SecurityUtils(JwtProvider jwtProvider) {
        this.jwtProvider = jwtProvider;
    }

    public UUID getCurrentUserId() {
        return jwtProvider.extractUserId(getTokenOrThrow());
    }

    public UUID getCurrentCompanyId() {
        return jwtProvider.extractCompanyId(getTokenOrThrow());
    }

    /** Returns true if the JWT bears the "superadmin" claim. */
    public boolean isSuperadmin() {
        return jwtProvider.extractSuperadmin(getTokenOrThrow());
    }

    public String getRawToken() {
        return getTokenOrThrow();
    }

    private String getTokenOrThrow() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            throw new AccessDeniedException("No active HTTP context.");
        }

        HttpServletRequest request = attrs.getRequest();
        String token = jwtProvider.resolveToken(request);
        if (token == null) {
            throw new AccessDeniedException("Missing or invalid JWT token.");
        }
        return token;
    }
}
