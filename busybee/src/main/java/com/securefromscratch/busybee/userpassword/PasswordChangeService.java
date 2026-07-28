package com.securefromscratch.busybee.userpassword;

import com.securefromscratch.busybee.registration.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class PasswordChangeService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public PasswordChangeService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void changePassword(String username, PasswordChangeRequest request) {
        String currentPasswordHash = userRepository.findPasswordHash(username)
                .orElseThrow(IncorrectCurrentPasswordException::new);
        if (!passwordEncoder.matches(request.currentPassword().exposeUnchecked(), currentPasswordHash)) {
            throw new IncorrectCurrentPasswordException();
        }
        userRepository.replacePasswordHash(username, passwordEncoder.encode(request.newPassword().exposeUnchecked()));
    }
}
