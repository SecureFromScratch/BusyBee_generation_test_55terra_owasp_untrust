package com.securefromscratch.busybee.aitask;

import org.owasp.untrust.vv.SingleLine;

public record TaskAssistanceRequest(SingleLine title, SingleLine description) {
}
