package com.securefromscratch.busybee.tasktransfer;

import java.util.List;
import java.util.Optional;

import org.owasp.untrust.vv.SingleLine;

public record ImportedTask(
        SingleLine name,
        Optional<SingleLine> desc,
        Optional<SingleLine> dueDate,
        Optional<SingleLine> dueTime,
        Optional<List<SingleLine>> responsibilityOf
) {
}
