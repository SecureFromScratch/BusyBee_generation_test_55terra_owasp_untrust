package com.securefromscratch.busybee.settings;

import java.util.Collection;

import com.securefromscratch.busybee.aicredential.AiCredentialStatusService;
import org.springframework.stereotype.Service;
import org.springframework.security.core.GrantedAuthority;

@Service
public class UserSettingsService {
    private static final int DEFAULT_SUMMARY_THRESHOLD = 5;

    private final UserSettingsRepository userSettingsRepository;
    private final AiCredentialStatusService aiCredentialStatusService;

    public UserSettingsService(
            UserSettingsRepository userSettingsRepository,
            AiCredentialStatusService aiCredentialStatusService
    ) {
        this.userSettingsRepository = userSettingsRepository;
        this.aiCredentialStatusService = aiCredentialStatusService;
    }

    public UserSettingsResponse settingsFor(String username, Collection<? extends GrantedAuthority> authorities) {
        int threshold = summaryThresholdFor(username);
        return new UserSettingsResponse(threshold, aiCredentialStatusService.statusFor(username, authorities));
    }

    public int summaryThresholdFor(String username) {
        return userSettingsRepository.findSummaryThreshold(username).orElse(DEFAULT_SUMMARY_THRESHOLD);
    }

    public UserSettingsResponse replace(
            String username,
            UserSettingsRequest request,
            Collection<? extends GrantedAuthority> authorities
    ) {
        int threshold = request.summaryThresholdComments().exposeUnchecked();
        userSettingsRepository.saveSummaryThreshold(username, threshold);
        return new UserSettingsResponse(threshold, aiCredentialStatusService.statusFor(username, authorities));
    }
}
