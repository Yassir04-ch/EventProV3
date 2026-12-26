package ma.eventpro.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

public class SecurityUtils {
    private SecurityUtils() {
    }

    public static String getCurrentKeycloakId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwtAuth) {
            Jwt jwt = jwtAuth.getToken();
            return jwt.getSubject();
        }
        return null;
    }

    public static void requireOwnership(String ownerKeycloakId) {
        String currentId = getCurrentKeycloakId();
        if (currentId == null || !currentId.equals(ownerKeycloakId)) {
            throw new org.springframework.security.access.AccessDeniedException("Access denied: not the owner");
        }
    }
}
