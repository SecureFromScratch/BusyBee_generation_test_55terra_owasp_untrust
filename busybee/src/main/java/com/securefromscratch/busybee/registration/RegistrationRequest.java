package com.securefromscratch.busybee.registration;

import org.owasp.untrust.vv.SingleLine;

public record RegistrationRequest(SingleLine username, SingleLine password) {
}
