package com.securefromscratch.busybee.configuration;

import java.util.ArrayList;
import java.util.List;

import com.securefromscratch.busybee.demosession.DemoSessionAuthenticationFilter;
import com.securefromscratch.busybee.demosession.DemoSessionProperties;
import com.securefromscratch.busybee.entitlement.EntitlementRepository;
import com.securefromscratch.busybee.registration.UserRepository;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
@EnableConfigurationProperties(DemoSessionProperties.class)
public class SecurityConfiguration {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, DemoSessionAuthenticationFilter demoSessionAuthenticationFilter)
            throws Exception {
        return http
                .authorizeHttpRequests(authorize -> authorize.anyRequest().permitAll())
                .addFilterBefore(demoSessionAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .formLogin(formLogin -> formLogin.defaultSuccessUrl("/main/main.html", true))
                .build();
    }

    @Bean
    UserDetailsService userDetailsService(UserRepository userRepository, EntitlementRepository entitlementRepository) {
        return username -> userRepository.findPasswordHash(username)
                .map(passwordHash -> {
                    List<GrantedAuthority> authorities = new ArrayList<>();
                    authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
                    entitlementRepository.findForUsername(username)
                            .forEach(entitlement -> authorities.add(new SimpleGrantedAuthority(entitlement.name())));
                    return User.withUsername(username).password(passwordHash).authorities(authorities).build();
                })
                .orElseThrow(() -> new UsernameNotFoundException("User was not found."));
    }
}
