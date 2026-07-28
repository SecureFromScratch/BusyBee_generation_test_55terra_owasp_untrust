package com.securefromscratch.busybee.commentsummary;

import java.util.Optional;

public record CommentSummaryResponse(
        String summary,
        int summarizedCommentCount,
        int currentCommentCount,
        Optional<String> summarizedLatestCommentAt,
        Optional<String> currentLatestCommentAt,
        boolean stale,
        String generatedBy,
        String credentialSource,
        String generatedAt
) {
}
