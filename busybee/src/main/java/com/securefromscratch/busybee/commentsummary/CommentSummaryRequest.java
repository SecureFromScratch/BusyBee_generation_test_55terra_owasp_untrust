package com.securefromscratch.busybee.commentsummary;

import org.owasp.untrust.vv.ViewableUuidValue;

public record CommentSummaryRequest(ViewableUuidValue taskid) {
}
