package com.securefromscratch.busybee.linkpreview;

import org.owasp.untrust.vv.SingleLine;
import org.owasp.untrust.vv.ViewableUuidValue;

public record TaskLinkPreviewRequest(ViewableUuidValue taskid, SingleLine url) {
}
