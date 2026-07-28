package com.securefromscratch.busybee.userpassword;

import org.owasp.untrust.vv.SingleLine;

public record PasswordChangeRequest(SingleLine currentPassword, SingleLine newPassword) {
}
