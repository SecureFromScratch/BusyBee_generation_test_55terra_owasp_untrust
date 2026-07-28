package com.securefromscratch.busybee.userpassword;

import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@PreAuthorize("denyAll()")
public class PasswordChangeController {
    private final PasswordChangeService passwordChangeService;

    public PasswordChangeController(PasswordChangeService passwordChangeService) {
        this.passwordChangeService = passwordChangeService;
    }

    @PutMapping("/user/password")
    @PreAuthorize("hasRole('USER')")
    public PasswordChangeResponse changePassword(@RequestBody PasswordChangeRequest request, Principal principal) {
        passwordChangeService.changePassword(principal.getName(), request);
        return new PasswordChangeResponse(true);
    }

    @ExceptionHandler(IncorrectCurrentPasswordException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @PreAuthorize("hasRole('USER')")
    public PasswordChangeErrorResponse incorrectCurrentPassword() {
        return new PasswordChangeErrorResponse("Current password is incorrect.");
    }
}
