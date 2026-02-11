package kane.rebalance.assig.util;

import org.springframework.security.core.context.SecurityContextHolder;
import kane.rebalance.assig.security.CustomUserDetails;

public final class UserContextUtil {

    private UserContextUtil() {}

    public static Long getCurrentUserId() {

        var auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()) {
            return null;
        }

        Object principal = auth.getPrincipal();

        if (principal instanceof CustomUserDetails userDetails) {
            return userDetails.getId();
        }

        throw new IllegalStateException("Authenticated principal is not CustomUserDetails");
    }
}
