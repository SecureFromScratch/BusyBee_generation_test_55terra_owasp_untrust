package com.securefromscratch.busybee.tasktransfer;

import java.util.List;

public record ExportedTask(
        String name,
        String desc,
        String dueDate,
        String dueTime,
        List<String> responsibilityOf
) {
}
