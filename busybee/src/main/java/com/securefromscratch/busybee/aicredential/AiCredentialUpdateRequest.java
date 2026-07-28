package com.securefromscratch.busybee.aicredential;

public record AiCredentialUpdateRequest(AiProviderValue provider, PendingAiApiKey apiKey) {
}
