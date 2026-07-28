package com.securefromscratch.busybee.settings;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@PreAuthorize("denyAll()")
public class UserSettingsController {
    private final UserSettingsService userSettingsService;

    public UserSettingsController(UserSettingsService userSettingsService) {
        this.userSettingsService = userSettingsService;
    }

    @GetMapping("/user/settings")
    @PreAuthorize("hasRole('USER')")
    public UserSettingsResponse settings(Authentication authentication) {
        return userSettingsService.settingsFor(authentication.getName(), authentication.getAuthorities());
    }

    @PutMapping("/user/settings")
    @PreAuthorize("hasRole('USER')")
    public UserSettingsResponse replace(@RequestBody UserSettingsRequest request, Authentication authentication) {
        return userSettingsService.replace(authentication.getName(), request, authentication.getAuthorities());
    }
}
