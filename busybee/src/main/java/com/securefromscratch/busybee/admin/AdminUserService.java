package com.securefromscratch.busybee.admin;

import java.util.List;

import com.securefromscratch.busybee.entitlement.Entitlement;
import com.securefromscratch.busybee.entitlement.EntitlementRepository;
import com.securefromscratch.busybee.registration.UserRepository;
import org.owasp.untrust.vv.SingleLine;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminUserService {
    private final UserRepository userRepository;
    private final EntitlementRepository entitlementRepository;

    public AdminUserService(UserRepository userRepository, EntitlementRepository entitlementRepository) {
        this.userRepository = userRepository;
        this.entitlementRepository = entitlementRepository;
    }

    public List<AdminUserResponse> search(SingleLine query) {
        return userRepository.findUsernamesContaining(query.exposeUnchecked()).stream()
                .map(this::responseFor)
                .toList();
    }

    @Transactional
    public AdminUserResponse replaceEntitlements(ReplaceEntitlementsRequest request) {
        String username = request.username().exposeUnchecked();
        List<Entitlement> entitlements = request.entitlements().stream()
                .map(entitlement -> entitlement.exposeUnchecked())
                .toList();
        entitlementRepository.replaceForUsername(username, entitlements);
        return responseFor(username);
    }

    private AdminUserResponse responseFor(String username) {
        List<String> entitlements = entitlementRepository.findForUsername(username).stream().map(Entitlement::name).toList();
        return new AdminUserResponse(username, false, entitlements, entitlements);
    }
}
