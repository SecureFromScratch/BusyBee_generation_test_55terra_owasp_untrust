package com.securefromscratch.busybee.registration;

import java.time.Clock;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class RegistrationService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    public RegistrationService(UserRepository userRepository, PasswordEncoder passwordEncoder, Clock clock) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
    }

    public void register(RegistrationRequest request) {
        String username = request.username().exposeUnchecked();
        if (userRepository.existsByUsername(username)) {
            throw new UsernameAlreadyRegisteredException();
        }

        userRepository.create(
                username,
                passwordEncoder.encode(request.password().exposeUnchecked()),
                clock.instant()
        );
    }
}
