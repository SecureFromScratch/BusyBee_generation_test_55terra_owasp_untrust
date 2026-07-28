package com.securefromscratch.busybee.registration;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@PreAuthorize("denyAll()")
public class RegistrationController {
    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping("/register")
    @PreAuthorize("permitAll()")
    public RegistrationResponse register(@RequestBody RegistrationRequest request) {
        registrationService.register(request);
        return new RegistrationResponse("/main/main.html");
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @org.springframework.web.bind.annotation.ExceptionHandler(UsernameAlreadyRegisteredException.class)
    @PreAuthorize("permitAll()")
    public ErrorResponse usernameAlreadyRegistered() {
        return new ErrorResponse("Username is already registered.");
    }

    public record ErrorResponse(String error) {
    }
}
