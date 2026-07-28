package com.securefromscratch.busybee.userprofile;

public record AuthenticationEndpointsResponse(String loginUrl, String logoutUrl, String changePasswordUrl) {
}
