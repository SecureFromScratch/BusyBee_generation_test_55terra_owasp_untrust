package com.securefromscratch.busybee.userprofile;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@PreAuthorize("denyAll()")
public class UserProfileController {
    private final UserProfileService userProfileService;

    public UserProfileController(UserProfileService userProfileService) {
        this.userProfileService = userProfileService;
    }

    @GetMapping("/user/profile")
    @PreAuthorize("hasRole('USER')")
    public UserProfileResponse profile(Authentication authentication) {
        return userProfileService.profileFor(authentication);
    }
}
