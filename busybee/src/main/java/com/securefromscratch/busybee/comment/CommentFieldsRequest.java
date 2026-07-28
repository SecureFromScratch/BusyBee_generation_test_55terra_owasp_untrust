package com.securefromscratch.busybee.comment;

import java.util.Optional;

import org.owasp.untrust.vv.SingleLine;
import org.owasp.untrust.vv.ViewableUuidValue;

public record CommentFieldsRequest(
        SingleLine text,
        ViewableUuidValue taskid,
        Optional<ViewableUuidValue> commentid
) {
}
