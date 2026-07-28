package com.securefromscratch.busybee.registration;

public final class UsernameAlreadyRegisteredException extends RuntimeException {
    public UsernameAlreadyRegisteredException() {
        super("Username is already registered.");
    }
}
