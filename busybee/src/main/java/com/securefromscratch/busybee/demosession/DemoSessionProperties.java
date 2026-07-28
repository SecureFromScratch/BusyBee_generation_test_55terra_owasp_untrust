package com.securefromscratch.busybee.demosession;

import java.time.Duration;
import java.util.Map;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "busybee.demo.sessions")
public record DemoSessionProperties(
        boolean enabled,
        Duration cookieMaxAge,
        Map<String, String> users
) {
}
