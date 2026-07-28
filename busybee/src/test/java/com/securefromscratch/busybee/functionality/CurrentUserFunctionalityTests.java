package com.securefromscratch.busybee.functionality;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"mysql", "test"})
class CurrentUserFunctionalityTests {
    @Autowired
    private MockMvc mvc;

    @Test
    void authenticatedUserCanReadCurrentUser() throws Exception {
        mvc.perform(get("/me")
                        .with(user("current-user").authorities(new SimpleGrantedAuthority("ROLE_USER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("current-user"))
                .andExpect(jsonPath("$.admin").value(false))
                .andExpect(jsonPath("$.entitlements").isEmpty())
                .andExpect(jsonPath("$.effectiveEntitlements").isEmpty());
    }
}
