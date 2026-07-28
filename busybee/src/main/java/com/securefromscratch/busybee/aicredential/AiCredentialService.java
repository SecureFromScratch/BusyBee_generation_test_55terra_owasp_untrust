package com.securefromscratch.busybee.aicredential;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

import org.owasp.untrust.vv.visibility.secret.SecretReference;
import org.owasp.untrust.vv.visibility.secret.vault.SpringVaultStringSecretStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.vault.core.VaultOperations;
import org.springframework.vault.core.VaultKeyValueOperationsSupport.KeyValueBackend;

@Service
public class AiCredentialService {
    private final AiCredentialRepository aiCredentialRepository;
    private final AiCredentialStatusService aiCredentialStatusService;
    private final SpringVaultStringSecretStore secretStore;
    private final VaultOperations vaultOperations;
    private final String vaultMount;

    public AiCredentialService(
            AiCredentialRepository aiCredentialRepository,
            AiCredentialStatusService aiCredentialStatusService,
            SpringVaultStringSecretStore secretStore,
            VaultOperations vaultOperations,
            @Value("${busybee.secrets.vault.mount}") String vaultMount
    ) {
        this.aiCredentialRepository = aiCredentialRepository;
        this.aiCredentialStatusService = aiCredentialStatusService;
        this.secretStore = secretStore;
        this.vaultOperations = vaultOperations;
        this.vaultMount = vaultMount;
    }

    public AiCredentialStatusResponse statusFor(String username, Collection<? extends GrantedAuthority> authorities) {
        return aiCredentialStatusService.statusFor(username, authorities);
    }

    @Transactional
    public AiCredentialStatusResponse replace(
            String username,
            AiCredentialUpdateRequest request,
            Collection<? extends GrantedAuthority> authorities
    ) {
        Optional<AiCredentialRepository.PersonalCredential> previousCredential = aiCredentialRepository.findForUsername(username);
        SecretReference reference = new SecretReference(UUID.randomUUID().toString());
        request.apiKey().hide(secretStore, reference, request.apiKey().suffix());
        AiCredentialRepository.PersonalCredential credential = new AiCredentialRepository.PersonalCredential(
                request.provider().exposeUnchecked(),
                reference.path(),
                request.apiKey().suffix()
        );
        aiCredentialRepository.save(username, credential);
        previousCredential.ifPresent(this::deleteSecret);
        return aiCredentialStatusService.statusFor(username, authorities, Optional.of(credential));
    }

    @Transactional
    public AiCredentialStatusResponse delete(String username, Collection<? extends GrantedAuthority> authorities) {
        Optional<AiCredentialRepository.PersonalCredential> previousCredential = aiCredentialRepository.findForUsername(username);
        previousCredential.ifPresent(this::deleteSecret);
        aiCredentialRepository.delete(username);
        return aiCredentialStatusService.statusFor(username, authorities, Optional.empty());
    }

    private void deleteSecret(AiCredentialRepository.PersonalCredential credential) {
        vaultOperations.opsForKeyValue(vaultMount, KeyValueBackend.KV_2).delete(credential.secretReference());
    }
}
