package com.qespe.customer_service.core.security.aop;

import com.qespe.customer_service.core.security.annotation.RequirePermission;
import com.qespe.customer_service.core.security.port.in.CheckUserPermissionService;
import com.qespe.customer_service.infrastructure.security.util.SecurityUtils;
import com.qespe.customer_service.shared.exception.AccessDeniedException;
import java.util.UUID;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class PermissionGuardAspect {

    private final CheckUserPermissionService checkUserPermissionService;
    private final SecurityUtils securityUtils;

    public PermissionGuardAspect(
            CheckUserPermissionService checkUserPermissionService,
            SecurityUtils securityUtils
    ) {
        this.checkUserPermissionService = checkUserPermissionService;
        this.securityUtils = securityUtils;
    }

    @Before("@annotation(requirePermission)")
    public void checkPermission(RequirePermission requirePermission) {
        // Superadmin bypass (consistent with auth-service aspect and frontend).
        if (securityUtils.isSuperadmin()) {
            return;
        }

        UUID userId = securityUtils.getCurrentUserId();
        UUID companyId = securityUtils.getCurrentCompanyId();

        if (companyId == null) {
            throw new AccessDeniedException("You must select a company before continuing.");
        }

        String permission = requirePermission.value();
        if (!checkUserPermissionService.hasPermission(userId, companyId, permission)) {
            throw new AccessDeniedException("Required permission missing: " + permission);
        }
    }
}
