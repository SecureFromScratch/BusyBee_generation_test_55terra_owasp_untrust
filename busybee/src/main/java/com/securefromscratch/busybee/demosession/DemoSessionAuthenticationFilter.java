package com.securefromscratch.busybee.demosession;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class DemoSessionAuthenticationFilter extends OncePerRequestFilter {
    private static final String SESSION_COOKIE_NAME = "JSESSIONID";
    private static final String SESSION_COOKIE_PREFIX = "JSESSIONID=";

    private final DemoSessionProperties properties;
    private final UserDetailsService userDetailsService;

    public DemoSessionAuthenticationFilter(DemoSessionProperties properties, UserDetailsService userDetailsService) {
        this.properties = properties;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
        FilterChain filterChain
    ) throws ServletException, IOException {
        if (properties.enabled()) {
            configuredSessionId(request).ifPresent(sessionId -> authenticate(
                    properties.users().get(sessionId),
                    sessionId,
                    response
            ));
        }
        filterChain.doFilter(request, response);
    }

    private Optional<String> configuredSessionId(HttpServletRequest request) {
        return Collections.list(request.getHeaders("Cookie")).stream()
                .flatMap(header -> Arrays.stream(header.split(";")))
                .map(String::trim)
                .filter(cookie -> cookie.startsWith(SESSION_COOKIE_PREFIX))
                .map(cookie -> cookie.substring(SESSION_COOKIE_NAME.length() + 1))
                .filter(properties.users()::containsKey)
                .findFirst();
    }

    private void authenticate(String username, String sessionId, HttpServletResponse response) {
        UserDetails user = userDetailsService.loadUserByUsername(username);
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(user, "", user.getAuthorities())
        );
        Cookie refreshedCookie = new Cookie(SESSION_COOKIE_NAME, sessionId);
        refreshedCookie.setPath("/");
        refreshedCookie.setMaxAge((int) properties.cookieMaxAge().toSeconds());
        response.addCookie(refreshedCookie);
    }

}
