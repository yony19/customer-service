package com.qespe.customer_service.infrastructure.security.adapter;

import com.qespe.customer_service.core.security.port.in.CheckUserPermissionService;
import com.qespe.customer_service.infrastructure.rest.client.PermissionRestClient;
import java.time.Duration;
import java.util.Set;
import java.util.UUID;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class PermissionClientAdapter implements CheckUserPermissionService {

    private static final String KEY_TEMPLATE = "permissions:%s:%s";

    private final RedisTemplate<String, Set<String>> redisTemplate;
    private final PermissionRestClient permissionRestClient;

    public PermissionClientAdapter(
            RedisTemplate<String, Set<String>> redisTemplate,
            PermissionRestClient permissionRestClient
    ) {
        this.redisTemplate = redisTemplate;
        this.permissionRestClient = permissionRestClient;
    }

    @Override
    public boolean hasPermission(UUID userId, UUID companyId, String permissionKey) {
        String key = String.format(KEY_TEMPLATE, userId, companyId);
        Set<String> cached = redisTemplate.opsForValue().get(key);
        if (cached != null) {
            return cached.contains(permissionKey);
        }

        Set<String> permissions = permissionRestClient.getPermissions(userId, companyId);
        redisTemplate.opsForValue().set(key, permissions, Duration.ofHours(6));
        return permissions.contains(permissionKey);
    }
}
