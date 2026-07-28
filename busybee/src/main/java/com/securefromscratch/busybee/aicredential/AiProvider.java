package com.securefromscratch.busybee.aicredential;

public enum AiProvider {
    GEMINI_FLASH("gemini", "gemini-2.5-flash-lite"),
    GPT_5_NANO("openai", "gpt-5-nano");

    private final String displayName;
    private final String model;

    AiProvider(String displayName, String model) {
        this.displayName = displayName;
        this.model = model;
    }

    public String displayName() {
        return displayName;
    }

    public String model() {
        return model;
    }
}
