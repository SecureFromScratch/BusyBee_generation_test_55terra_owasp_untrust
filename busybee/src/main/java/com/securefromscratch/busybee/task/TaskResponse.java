package com.securefromscratch.busybee.task;

import java.util.List;
import java.util.Optional;

import com.securefromscratch.busybee.comment.CommentResponse;
import com.securefromscratch.busybee.commentsummary.CommentSummaryResponse;

public record TaskResponse(
        String taskid,
        String name,
        String desc,
        String dueDate,
        String dueTime,
        String createdBy,
        List<String> responsibilityOf,
        String creationDatetime,
        boolean done,
        Optional<CommentSummaryResponse> commentSummary,
        List<Object> linkPreviews,
        List<CommentResponse> comments
) {
}
