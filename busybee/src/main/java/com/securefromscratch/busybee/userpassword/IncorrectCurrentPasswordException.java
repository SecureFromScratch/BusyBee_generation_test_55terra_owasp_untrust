package com.securefromscratch.busybee.userpassword;

public class IncorrectCurrentPasswordException extends RuntimeException {
    public IncorrectCurrentPasswordException() {
        super("Current password is incorrect.");
    }
}
