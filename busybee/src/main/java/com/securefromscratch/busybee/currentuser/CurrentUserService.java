package com.securefromscratch.busybee.currentuser;

import java.util.Collection;
import java.util.List;

import com.securefromscratch.busybee.entitlement.Entitlement;
import com.securefromscratch.busybee.entitlement.EntitlementRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {
    private final EntitlementRepository entitlementRepository;

    public CurrentUserService(EntitlementRepository entitlementRepository) {
        this.entitlementRepository = entitlementRepository;
    }

    public CurrentUserResponse currentUser(String username, Collection<? extends GrantedAuthority> authorities) {
        boolean admin = authorities.stream().anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        List<String> entitlements = entitlementRepository.findForUsername(username).stream().map(Entitlement::name).toList();
        List<String> effectiveEntitlements = admin
                ? List.of(Entitlement.values()).stream().map(Entitlement::name).toList()
                : entitlements;
        return new CurrentUserResponse(username, admin, entitlements, effectiveEntitlements);
    }
}
