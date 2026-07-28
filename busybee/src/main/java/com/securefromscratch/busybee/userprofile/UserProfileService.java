package com.securefromscratch.busybee.userprofile;

import com.securefromscratch.busybee.currentuser.CurrentUserResponse;
import com.securefromscratch.busybee.currentuser.CurrentUserService;
import com.securefromscratch.busybee.settings.UserSettingsResponse;
import com.securefromscratch.busybee.settings.UserSettingsService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class UserProfileService {
    private static final AuthenticationEndpointsResponse AUTHENTICATION_ENDPOINTS = new AuthenticationEndpointsResponse(
            "/login",
            "/logout",
            "/user/password"
    );

    private final CurrentUserService currentUserService;
    private final UserSettingsService userSettingsService;

    public UserProfileService(CurrentUserService currentUserService, UserSettingsService userSettingsService) {
        this.currentUserService = currentUserService;
        this.userSettingsService = userSettingsService;
    }

    public UserProfileResponse profileFor(Authentication authentication) {
        CurrentUserResponse currentUser = currentUserService.currentUser(
                authentication.getName(),
                authentication.getAuthorities()
        );
        UserSettingsResponse settings = userSettingsService.settingsFor(
                authentication.getName(),
                authentication.getAuthorities()
        );
        return new UserProfileResponse(
                currentUser.username(),
                currentUser.admin(),
                currentUser.entitlements(),
                currentUser.effectiveEntitlements(),
                settings,
                AUTHENTICATION_ENDPOINTS
        );
    }
}
