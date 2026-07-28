package com.securefromscratch.busybee.admin;

import java.util.List;

public record AdminUserResponse(
        String username,
        boolean admin,
        List<String> entitlements,
        List<String> effectiveEntitlements
) {
}
