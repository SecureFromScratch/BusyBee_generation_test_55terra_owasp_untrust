package com.securefromscratch.busybee.userprofile;

import java.util.List;

import com.securefromscratch.busybee.settings.UserSettingsResponse;

public record UserProfileResponse(
        String username,
        boolean admin,
        List<String> entitlements,
        List<String> effectiveEntitlements,
        UserSettingsResponse settings,
        AuthenticationEndpointsResponse authentication
) {
}
