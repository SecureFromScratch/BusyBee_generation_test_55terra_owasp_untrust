package com.securefromscratch.busybee.aicredential;

import java.util.Collection;

import org.owasp.untrust.vv.visibility.secret.vault.SpringVaultStringSecretStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

@Service
public class AiCredentialStatusService {
    private final String serverApiKey;
    private final AiCredentialRepository aiCredentialRepository;

    public AiCredentialStatusService(
            @Value("${busybee.ai.gemini.api-key:}") String serverApiKey,
            AiCredentialRepository aiCredentialRepository
    ) {
        this.serverApiKey = serverApiKey;
        this.aiCredentialRepository = aiCredentialRepository;
    }

    public AiCredentialStatusResponse statusFor(String username, Collection<? extends GrantedAuthority> authorities) {
        return statusFor(username, authorities, aiCredentialRepository.findForUsername(username));
    }

    AiCredentialStatusResponse statusFor(
            String username,
            Collection<? extends GrantedAuthority> authorities,
            java.util.Optional<AiCredentialRepository.PersonalCredential> personalCredential
    ) {
        boolean serverCredentialAvailable = !serverApiKey.isBlank();
        boolean serverCredentialAllowed = authorities.stream().anyMatch(
                authority -> authority.getAuthority().equals("AI_ENABLED") || authority.getAuthority().equals("ROLE_ADMIN")
        );
        AiProvider provider = personalCredential.map(AiCredentialRepository.PersonalCredential::provider)
                .orElse(AiProvider.GEMINI_FLASH);
        boolean personalCredentialConfigured = personalCredential.isPresent();
        String personalCredentialSuffix = personalCredential.map(AiCredentialRepository.PersonalCredential::suffix).orElse("");
        String selection = personalCredentialConfigured
                ? "PERSONAL_KEY"
                : serverCredentialAvailable && serverCredentialAllowed ? "SERVER_KEY" : "UNAVAILABLE";
        return new AiCredentialStatusResponse(
                provider.displayName(),
                provider.model(),
                provider.name(),
                personalCredentialConfigured,
                personalCredentialSuffix,
                serverCredentialAvailable,
                serverCredentialAllowed,
                selection
        );
    }
}
