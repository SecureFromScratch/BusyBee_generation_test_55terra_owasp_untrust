package com.securefromscratch.busybee.task;

import org.owasp.untrust.vv.ViewableUuidValue;

public record MarkTaskDoneRequest(ViewableUuidValue taskid) {
}
