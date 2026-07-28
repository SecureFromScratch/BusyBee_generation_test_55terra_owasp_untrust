package com.securefromscratch.busybee.configuration;

import java.time.Clock;
import java.net.URI;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import org.owasp.untrust.vv.visibility.secret.vault.SpringVaultStringSecretStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.vault.authentication.TokenAuthentication;
import org.springframework.vault.client.VaultEndpoint;
import org.springframework.vault.core.VaultOperations;
import org.springframework.vault.core.VaultTemplate;

@Configuration
public class ApplicationConfiguration {
    @Bean
    ObjectMapper objectMapper() {
        return new ObjectMapper().registerModule(new Jdk8Module());
    }

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    VaultOperations vaultOperations(
            @Value("${busybee.secrets.vault.uri}") String vaultUri,
            @Value("${busybee.secrets.vault.token}") String vaultToken
    ) {
        return new VaultTemplate(VaultEndpoint.from(URI.create(vaultUri)), new TokenAuthentication(vaultToken));
    }

    @Bean
    SpringVaultStringSecretStore vaultStringSecretStore(
            VaultOperations vaultOperations,
            @Value("${busybee.secrets.vault.mount}") String vaultMount
    ) {
        return new SpringVaultStringSecretStore(vaultOperations, vaultMount);
    }
}
