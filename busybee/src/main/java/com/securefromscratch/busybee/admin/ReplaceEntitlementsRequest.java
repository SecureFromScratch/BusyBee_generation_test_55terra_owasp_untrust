package com.securefromscratch.busybee.admin;

import java.util.List;

import com.securefromscratch.busybee.entitlement.EntitlementValue;
import org.owasp.untrust.vv.SingleLine;

public record ReplaceEntitlementsRequest(SingleLine username, List<EntitlementValue> entitlements) {
}
