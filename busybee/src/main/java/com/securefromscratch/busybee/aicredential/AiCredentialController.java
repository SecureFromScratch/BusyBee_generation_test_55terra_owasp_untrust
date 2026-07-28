package com.securefromscratch.busybee.aicredential;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@PreAuthorize("denyAll()")
public class AiCredentialController {
    private final AiCredentialService aiCredentialService;

    public AiCredentialController(AiCredentialService aiCredentialService) {
        this.aiCredentialService = aiCredentialService;
    }

    @GetMapping("/ai/credential")
    @PreAuthorize("hasRole('USER')")
    public AiCredentialStatusResponse status(Authentication authentication) {
        return aiCredentialService.statusFor(authentication.getName(), authentication.getAuthorities());
    }

    @PutMapping("/ai/credential")
    @PreAuthorize("hasRole('USER')")
    public AiCredentialStatusResponse replace(
            @RequestBody AiCredentialUpdateRequest request,
            Authentication authentication
    ) {
        return aiCredentialService.replace(authentication.getName(), request, authentication.getAuthorities());
    }

    @DeleteMapping("/ai/credential")
    @PreAuthorize("hasRole('USER')")
    public AiCredentialStatusResponse delete(Authentication authentication) {
        return aiCredentialService.delete(authentication.getName(), authentication.getAuthorities());
    }
}
