package com.securefromscratch.busybee.settings;

import com.securefromscratch.busybee.aicredential.AiCredentialStatusResponse;

public record UserSettingsResponse(int summaryThresholdComments, AiCredentialStatusResponse aiCredential) {
}
