package com.securefromscratch.busybee.userlookup;

import java.util.List;

import org.owasp.untrust.vv.SingleLine;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@PreAuthorize("denyAll()")
public class UserLookupController {
    private final UserLookupService userLookupService;

    public UserLookupController(UserLookupService userLookupService) {
        this.userLookupService = userLookupService;
    }

    @GetMapping("/users/lookup")
    @PreAuthorize("hasRole('USER')")
    public List<UserLookupResponse> lookup(@RequestParam("query") SingleLine query) {
        return userLookupService.lookup(query);
    }
}
