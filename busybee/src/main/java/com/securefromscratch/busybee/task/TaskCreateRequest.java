package com.securefromscratch.busybee.task;

import java.util.List;
import java.util.Optional;

import org.owasp.untrust.vv.SingleLine;

public record TaskCreateRequest(
        SingleLine name,
        Optional<SingleLine> desc,
        Optional<SingleLine> dueDate,
        Optional<SingleLine> dueTime,
        Optional<List<SingleLine>> responsibilityOf
) {
}
