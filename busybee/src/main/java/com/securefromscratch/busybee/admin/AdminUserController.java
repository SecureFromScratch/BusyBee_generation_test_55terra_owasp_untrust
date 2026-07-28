package com.securefromscratch.busybee.admin;

import java.util.List;

import org.owasp.untrust.vv.SingleLine;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@PreAuthorize("denyAll()")
public class AdminUserController {
    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    @GetMapping("/admin/users")
    @PreAuthorize("hasRole('ADMIN')")
    public List<AdminUserResponse> search(@RequestParam("query") SingleLine query) {
        return adminUserService.search(query);
    }

    @PostMapping("/admin/user-entitlements")
    @PreAuthorize("hasRole('ADMIN')")
    public AdminUserResponse replaceEntitlements(@RequestBody ReplaceEntitlementsRequest request) {
        return adminUserService.replaceEntitlements(request);
    }
}
